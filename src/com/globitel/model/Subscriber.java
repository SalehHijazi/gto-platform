package com.globitel.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates: Aggregation ("HAS-A" Relationship)
 * A Subscriber HAS-A collection of CallDetailRecords.
 */
public class Subscriber {
    
    private String phoneNumber;
    
    // Aggregation: The Subscriber contains a List of records.
    private List<CallDetailRecord> callHistory;

    public Subscriber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        // Initialize the empty list (Day 3 Collections intro!)
        this.callHistory = new ArrayList<>();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Add a single record to this subscriber's history
    public void addRecord(CallDetailRecord record) {
        this.callHistory.add(record);
    }

    // Get the full list of records
    public List<CallDetailRecord> getCallHistory() {
        return callHistory;
    }

    // Calculate the total bill for this specific subscriber
    public double calculateTotalBill() {
        double total = 0.0;
        for (CallDetailRecord cdr : callHistory) {
            total += cdr.calculateCost(); // Polymorphism!
        }
        return total;
    }
}
