package com.globitel.billing;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import com.globitel.core.CallStatus;
import com.globitel.model.CallDetailRecord;
import com.globitel.model.DataSessionRecord;
import com.globitel.model.Subscriber;
import com.globitel.model.VoiceCallRecord;

/**
 * A concurrent worker task that processes a slice of raw CDR log entries.
 *
 * <p>Implements {@link Runnable} to separate the processing task from the thread
 * that executes it. Each instance is assigned an exclusive chunk of the raw log
 * array and writes results directly into shared, thread-safe data structures
 * provided by the orchestrating {@link BillingEngine}.</p>
 *
 * <p>Error handling is non-blocking: malformed records are added to a shared
 * error queue rather than written to disk directly, ensuring that file I/O
 * remains single-threaded after all workers complete.</p>
 */
public class LogProcessor implements Runnable {

    private final String[]                                logChunk;
    private final ConcurrentLinkedQueue<CallDetailRecord> allCdrs;
    private final ConcurrentHashMap<String, Subscriber>   subscribers;
    private final AtomicInteger                           successCounter;
    private final ConcurrentLinkedQueue<String>           errorQueue;

    public LogProcessor(String[] logChunk,
                        ConcurrentLinkedQueue<CallDetailRecord> allCdrs,
                        ConcurrentHashMap<String, Subscriber> subscribers,
                        AtomicInteger successCounter,
                        ConcurrentLinkedQueue<String> errorQueue) {
        this.logChunk       = logChunk;
        this.allCdrs        = allCdrs;
        this.subscribers    = subscribers;
        this.successCounter = successCounter;
        this.errorQueue     = errorQueue;
    }

    @Override
    public void run() {
        System.out.println("  [" + Thread.currentThread().getName() + "] started — "
                + logChunk.length + " record(s) assigned.");

        for (String log : logChunk) {
            try {
                String[]   fields         = log.split(",");
                String     callId         = fields[0];
                String     callerNumber   = fields[1];
                String     receiverNumber = fields[2];
                int        duration       = Integer.parseInt(fields[3]);
                CallStatus status         = CallStatus.fromString(fields[4]);

                // Route to the appropriate concrete record type based on the call ID prefix
                CallDetailRecord cdr;
                if (callId.startsWith("DAT")) {
                    cdr = new DataSessionRecord(callId, callerNumber, receiverNumber, duration, status);
                } else {
                    cdr = new VoiceCallRecord(callId, callerNumber, receiverNumber, duration, status);
                }

                allCdrs.offer(cdr);

                if (status == CallStatus.SUCCESS) {
                    successCounter.incrementAndGet();
                }

                // Atomically create a Subscriber for this caller if one does not already exist,
                // then append the record. computeIfAbsent() is a single atomic operation on
                // ConcurrentHashMap, avoiding the race condition of a check-then-act sequence.
                subscribers.computeIfAbsent(callerNumber, Subscriber::new)
                           .addRecord(cdr);

            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                errorQueue.offer(log + " | Reason: " + e.getMessage());
                System.err.println("  [" + Thread.currentThread().getName() + "] Malformed record — queued for error log: " + log);
            }
        }

        System.out.println("  [" + Thread.currentThread().getName() + "] finished.");
    }
}
