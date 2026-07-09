package com.globitel.billing;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import com.globitel.model.CallDetailRecord;
import com.globitel.model.DataSessionRecord;
import com.globitel.model.Subscriber;
import com.globitel.model.VoiceCallRecord;

public class BillingEngine {
    
    public static void main(String[] args) {

        // Raw CDR data: We now have DAT (Data) and CDR (Voice) prefixes
        String[] rawLogs = {
            "CDR-001,0799001001,0799002002,125,SUCCESS",
            "DAT-001,0799001001,INTERNET,45,SUCCESS",       // Data Session
            "CDR-002,0799003003,0799004004,43,FAILED",
            "CDR-00X,0799005005,0799006006,BAD_DATA,SUCCESS", 
            "DAT-002,0799003003,INTERNET,310,SUCCESS",      // Data Session
            "CDR-00Y,0799009009",                            
            "CDR-004,0799007007,0799008008,0,DROPPED"
        };

        int totalSuccessfulCalls = 0;
        double totalRevenue = 0.0;

        System.out.println("=== Globitel Billing Engine — Day 2 Finale (Aggregation) ===\n");

        // Create a single Subscriber to demonstrate Aggregation
        Subscriber targetSubscriber = new Subscriber("0799001001");

        try (BufferedWriter errorWriter = new BufferedWriter(new FileWriter("data/error.log", true))) {
            
            for (int i = 0; i < rawLogs.length; i++) {
                
                try {
                    String[] fields = rawLogs[i].split(",");
                    
                    String callId = fields[0];
                    String callerNumber = fields[1];
                    String receiverNumber = fields[2];
                    int duration = Integer.parseInt(fields[3]); 
                    String status = fields[4];

                    CallDetailRecord cdr;
                    
                    if (callId.startsWith("DAT")) {
                        cdr = new DataSessionRecord(callId, callerNumber, receiverNumber, duration, status);
                    } else {
                        cdr = new VoiceCallRecord(callId, callerNumber, receiverNumber, duration, status);
                    }

                    // Aggregation: Add the record to the Subscriber if they are the caller
                    if (callerNumber.equals(targetSubscriber.getPhoneNumber())) {
                        targetSubscriber.addRecord(cdr);
                    }
                } 
                catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    System.err.println("  [!] ERROR parsing record -> Writing to error.log: " + rawLogs[i]);
                    errorWriter.write(rawLogs[i] + " | Reason: " + e.getMessage());
                    errorWriter.newLine();
                }
            }

        } catch (IOException e) {
            System.err.println("CRITICAL: Failed to open or write to error.log. " + e.getMessage());
        }

        System.out.println("\n=== Billing complete. " + rawLogs.length + " total records processed. ===");
        
        // Output the Subscriber's bill using their aggregated records
        System.out.println("\n--- Bill for Subscriber: " + targetSubscriber.getPhoneNumber() + " ---");
        System.out.println("Total Records on file: " + targetSubscriber.getCallHistory().size());
        System.out.println("Total Amount Due: $" + String.format("%.2f", targetSubscriber.calculateTotalBill()));
    }
}
