package com.globitel.billing;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import com.globitel.core.CallStatus;
import com.globitel.model.CallDetailRecord;
import com.globitel.model.Subscriber;

/**
 * Entry point and orchestrator for the GTO Billing Engine.
 *
 * <p>Coordinates the full CDR ingestion pipeline: splitting raw log data across
 * multiple worker threads, waiting for all threads to complete, flushing error
 * records to disk, and generating subscriber bills and platform-wide statistics.</p>
 *
 * <p>All shared state is held in concurrent data structures to ensure correctness
 * under parallel execution. Billing output and stream analytics are computed
 * single-threaded after all workers have terminated.</p>
 */
public class BillingEngine {

    private static final int NUM_THREADS = 3;

    public static void main(String[] args) throws InterruptedException {

        // Simulated CDR feed — format: callId, callerNumber, receiverNumber, durationSeconds, status
        String[] rawLogs = {
            "CDR-001,0799001001,0799002002,125,SUCCESS",
            "DAT-001,0799001001,INTERNET,45,SUCCESS",
            "CDR-002,0799003003,0799004004,43,FAILED",
            "CDR-00X,0799005005,0799006006,BAD_DATA,SUCCESS",
            "DAT-002,0799003003,INTERNET,310,SUCCESS",
            "CDR-00Y,0799009009",
            "CDR-004,0799007007,0799008008,0,DROPPED"
        };

        System.out.println("=== Globitel Billing Engine ===\n");

        // Thread-safe shared state — written by workers, read by main after join()
        ConcurrentLinkedQueue<CallDetailRecord> allCdrs      = new ConcurrentLinkedQueue<>();
        ConcurrentHashMap<String, Subscriber>   subscribers  = new ConcurrentHashMap<>();
        AtomicInteger                           successCount = new AtomicInteger(0);
        ConcurrentLinkedQueue<String>           errorQueue   = new ConcurrentLinkedQueue<>();

        // Distribute the log array across worker threads and start them
        String[][] chunks = splitIntoChunks(rawLogs, NUM_THREADS);
        Thread[]   threads = new Thread[NUM_THREADS];

        System.out.println("Launching " + NUM_THREADS + " worker threads...\n");

        for (int t = 0; t < NUM_THREADS; t++) {
            LogProcessor task = new LogProcessor(chunks[t], allCdrs, subscribers, successCount, errorQueue);
            threads[t] = new Thread(task, "Worker-" + (t + 1));
            threads[t].start();
        }

        // Block until all workers have finished before reading shared state
        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("\nAll workers finished. Writing errors and computing bills...");

        // Write all queued error entries to disk — single-threaded after join(), no synchronisation needed
        if (!errorQueue.isEmpty()) {
            try (BufferedWriter errorWriter = new BufferedWriter(new FileWriter("data/error.log", true))) {
                for (String entry : errorQueue) {
                    errorWriter.write(entry);
                    errorWriter.newLine();
                }
            } catch (IOException e) {
                System.err.println("CRITICAL: Cannot write to error.log — " + e.getMessage());
            }
        }

        // Subscriber billing output
        System.out.println("\n=== Billing complete. " + rawLogs.length + " total records submitted. ===");
        double totalRevenue = 0.0;

        for (Subscriber sub : subscribers.values()) {
            double billAmount = sub.calculateTotalBill();
            totalRevenue += billAmount;
            System.out.println("\n--- Subscriber: " + sub.getPhoneNumber() + " ---");
            System.out.println("  Records : " + sub.getCallHistory().size());
            System.out.println("  Due     : $" + String.format("%.2f", billAmount));
        }

        // Stream analytics — take a consistent snapshot of the queue before running pipelines
        List<CallDetailRecord> cdrSnapshot = allCdrs.stream().collect(Collectors.toList());

        System.out.println("\n=== Stream Analytics ===");

        int totalSuccessDuration = cdrSnapshot.stream()
                .filter(cdr -> cdr.getStatus() == CallStatus.SUCCESS)
                .mapToInt(CallDetailRecord::getDuration)
                .sum();

        List<String> successCallIds = cdrSnapshot.stream()
                .filter(cdr -> cdr.getStatus() == CallStatus.SUCCESS)
                .map(CallDetailRecord::getCallId)
                .collect(Collectors.toList());

        System.out.println("Successful records        : " + successCount.get());
        System.out.println("Total duration (SUCCESS)  : " + totalSuccessDuration + " seconds");
        System.out.println("Successful call IDs       : " + successCallIds);

        cdrSnapshot.stream()
                .filter(cdr -> cdr.getStatus() == CallStatus.SUCCESS)
                .mapToInt(CallDetailRecord::getDuration)
                .average()
                .ifPresent(avg ->
                    System.out.println("Average duration (SUCCESS): " + String.format("%.1f", avg) + " seconds"));

        System.out.println("\n=== System Statistics ===");
        System.out.println("Total Successful Calls   : " + successCount.get());
        System.out.println("Total Revenue Generated  : $" + String.format("%.2f", totalRevenue));
    }

    /**
     * Divides a source array into {@code numChunks} roughly equal sub-arrays.
     * Ceiling division is used to ensure that no elements are lost when the
     * array length does not divide evenly (e.g. 7 records across 3 threads
     * produces chunks of sizes 3, 3, and 1).
     */
    private static String[][] splitIntoChunks(String[] source, int numChunks) {
        int chunkSize = (int) Math.ceil((double) source.length / numChunks);
        String[][] chunks = new String[numChunks][];
        for (int i = 0; i < numChunks; i++) {
            int from = i * chunkSize;
            int to   = Math.min(from + chunkSize, source.length);
            chunks[i] = (from < source.length)
                    ? Arrays.copyOfRange(source, from, to)
                    : new String[0];
        }
        return chunks;
    }
}
