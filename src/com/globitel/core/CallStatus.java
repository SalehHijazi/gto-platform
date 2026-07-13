package com.globitel.core;

/**
 * Represents the possible outcome states of a call or data session.
 * Each constant carries a numeric status code and a human-readable description.
 * Use {@link #fromString(String)} to safely resolve a raw log value to a constant.
 */
public enum CallStatus {

    SUCCESS( 1, "Call Connected Successfully"),
    FAILED (-1, "Call Failed to Connect"),
    DROPPED( 0, "Call Dropped Mid-session");

    private final int    statusCode;
    private final String description;

    CallStatus(int statusCode, String description) {
        this.statusCode  = statusCode;
        this.description = description;
    }

    public int    getStatusCode()  { return statusCode; }
    public String getDescription() { return description; }

    /**
     * Resolves a raw status string from a log entry to the corresponding enum constant.
     * The comparison is case-insensitive. Returns {@code FAILED} for any unrecognised value,
     * preventing a single malformed record from crashing the ingestion pipeline.
     */
    public static CallStatus fromString(String statusStr) {
        for (CallStatus status : CallStatus.values()) {
            if (status.name().equalsIgnoreCase(statusStr)) {
                return status;
            }
        }
        return FAILED;
    }
}
