package com.globitel.model;

import com.globitel.core.TariffConfiguration;

/**
 * Demonstrates: Inheritance, Polymorphism (Overriding)
 */
public class DataSessionRecord extends CallDetailRecord {

    public DataSessionRecord(String callId, String callerNumber, String receiverNumber, int duration, String status) {
        super(callId, callerNumber, receiverNumber, duration, status);
    }

    /**
     * Demonstrates: Method Overriding (from the Billable interface)
     * Data sessions are charged based on MB transferred. 
     * Since our logs only have "duration", we'll simulate MB by assuming 2MB downloaded per second.
     */
    @Override
    public double calculateCost() {
        if (!status.equals("SUCCESS")) {
            return 0.0;
        }

        // Simulate MB downloaded based on duration
        int megabytes = duration * 2; 
        
        // Use the Singleton to get the global rate
        double rate = TariffConfiguration.getInstance().getDataRatePerMb();
        
        return megabytes * rate;
    }
}
