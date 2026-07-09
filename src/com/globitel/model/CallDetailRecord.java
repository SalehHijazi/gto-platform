package com.globitel.model;

public abstract class CallDetailRecord implements Billable {

    protected String callId;
    protected String callerNumber;
    protected String receiverNumber;
    protected int duration;
    protected String status;

    public CallDetailRecord(String callId, String callerNumber, String receiverNumber, int duration, String status) {
        this.callId = callId;
        this.callerNumber = callerNumber;
        this.receiverNumber = receiverNumber;
        this.duration = duration;
        this.status = status;
    }

    public String getCallId() {
        return callId;
    }

    public String getCallerNumber() {
        return callerNumber;
    }

    public String getReceiverNumber() {
        return receiverNumber;
    }

    public int getDuration() {
        return duration;
    }

    public String getStatus() {
        return status;
    }

    public void setCallId(String callId) {
        this.callId = callId;
    }

    public void setCallerNumber(String callerNumber) {
        this.callerNumber = callerNumber;
    }

    public void setReceiverNumber(String receiverNumber) {
        this.receiverNumber = receiverNumber;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
