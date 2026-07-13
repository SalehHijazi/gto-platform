package com.globitel.model;

import com.globitel.core.CallStatus;

/**
 * Abstract base class representing a Call Detail Record (CDR).
 *
 * <p>Encapsulates the common fields shared by all usage record types in the
 * GTO billing system. Subclasses are required to provide a concrete
 * implementation of {@link #calculateCost()}, allowing the billing engine
 * to process voice and data records through a single unified interface.</p>
 */
public abstract class CallDetailRecord implements Billable {

    protected String     callId;
    protected String     callerNumber;
    protected String     receiverNumber;
    protected int        duration;
    protected CallStatus status;

    public CallDetailRecord(String callId, String callerNumber,
                            String receiverNumber, int duration, CallStatus status) {
        this.callId         = callId;
        this.callerNumber   = callerNumber;
        this.receiverNumber = receiverNumber;
        this.duration       = duration;
        this.status         = status;
    }

    public String     getCallId()         { return callId; }
    public String     getCallerNumber()   { return callerNumber; }
    public String     getReceiverNumber() { return receiverNumber; }
    public int        getDuration()       { return duration; }
    public CallStatus getStatus()         { return status; }

    public void setCallId(String callId)               { this.callId = callId; }
    public void setCallerNumber(String callerNumber)   { this.callerNumber = callerNumber; }
    public void setReceiverNumber(String receiverNumber) { this.receiverNumber = receiverNumber; }
    public void setDuration(int duration)              { this.duration = duration; }
    public void setStatus(CallStatus status)           { this.status = status; }
}
