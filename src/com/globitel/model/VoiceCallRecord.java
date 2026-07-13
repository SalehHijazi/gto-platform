package com.globitel.model;

import com.globitel.core.CallStatus;
import com.globitel.core.TariffConfiguration;

/**
 * Represents a voice call usage record.
 *
 * <p>Billing is calculated per minute using the configured voice rate.
 * Duration in seconds is converted to minutes using ceiling division,
 * which ensures that any partial minute is charged as a full minute —
 * consistent with standard telecom billing conventions.</p>
 *
 * <p>Returns a cost of {@code 0.0} for any record that did not result
 * in a {@code SUCCESS} status.</p>
 */
public class VoiceCallRecord extends CallDetailRecord {

    public VoiceCallRecord(String callId, String callerNumber,
                           String receiverNumber, int duration, CallStatus status) {
        super(callId, callerNumber, receiverNumber, duration, status);
    }

    @Override
    public double calculateCost() {
        if (status != CallStatus.SUCCESS) {
            return 0.0;
        }
        // Ceiling division: a 61-second call is billed as 2 full minutes
        double minutes = Math.ceil(duration / 60.0);
        double rate    = TariffConfiguration.getInstance().getVoiceRatePerMinute();
        return minutes * rate;
    }
}
