package com.globitel.model;

import com.globitel.core.TariffConfiguration;

/**
 * Demonstrates: Inheritance, Polymorphism (Overriding)
 */
public class VoiceCallRecord extends CallDetailRecord {

    public VoiceCallRecord(String callId, String callerNumber, String receiverNumber, int duration, String status) {
        // Calls the parent constructor (CallDetailRecord)
        super(callId, callerNumber, receiverNumber, duration, status);
    }

    /**
     * Demonstrates: Method Overriding (from the Billable interface)
     * Voice calls are charged per minute.
     */
    @Override
    public double calculateCost() {
        if (!status.equals("SUCCESS")) {
            return 0.0;
        }
        
        // Convert seconds to minutes, round up
        double minutes = Math.ceil(duration / 60.0);
        
        // Use the Singleton to get the global rate
        double rate = TariffConfiguration.getInstance().getVoiceRatePerMinute();
        
        return minutes * rate;
    }
}
