package com.globitel.model;

import com.globitel.core.CallStatus;
import com.globitel.core.TariffConfiguration;

/**
 * Represents a mobile data session usage record.
 *
 * <p>Data volume is simulated at a rate of 2 MB per second of session duration.
 * Billing is then applied per megabyte using the configured data rate.</p>
 *
 * <p>Returns a cost of {@code 0.0} for any record that did not result
 * in a {@code SUCCESS} status.</p>
 */
public class DataSessionRecord extends CallDetailRecord {

    public DataSessionRecord(String callId, String callerNumber,
                             String receiverNumber, int duration, CallStatus status) {
        super(callId, callerNumber, receiverNumber, duration, status);
    }

    @Override
    public double calculateCost() {
        if (status != CallStatus.SUCCESS) {
            return 0.0;
        }
        // Simulated data volume: 2 MB downloaded per second of session duration
        int    megabytes = duration * 2;
        double rate      = TariffConfiguration.getInstance().getDataRatePerMb();
        return megabytes * rate;
    }
}
