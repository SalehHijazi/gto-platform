package com.globitel.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a network subscriber account and their associated usage history.
 *
 * <p>Maintains an ordered list of {@link CallDetailRecord} objects and provides
 * a method to calculate the total billable amount by delegating cost calculation
 * to each record's own implementation — leveraging polymorphism to handle both
 * voice and data records transparently.</p>
 *
 * <p>All mutating methods are {@code synchronized} to ensure safe concurrent
 * access when records are appended by multiple worker threads during ingestion.</p>
 */
public class Subscriber {

    private final String                 phoneNumber;
    private final List<CallDetailRecord> callHistory = new ArrayList<>();

    public Subscriber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    /** Appends a usage record to this subscriber's history. Thread-safe. */
    public synchronized void addRecord(CallDetailRecord record) {
        callHistory.add(record);
    }

    /** Returns the full call history. Thread-safe. */
    public synchronized List<CallDetailRecord> getCallHistory() {
        return callHistory;
    }

    /**
     * Calculates the total billable amount by summing the cost of every
     * record in this subscriber's history. Thread-safe.
     */
    public synchronized double calculateTotalBill() {
        double total = 0.0;
        for (CallDetailRecord cdr : callHistory) {
            total += cdr.calculateCost();
        }
        return total;
    }
}
