package com.globitel.core;

/**
 * Demonstrates: Enums, Enum Constructors, Enum Strings
 */
public enum CallStatus {
    SUCCESS(1, "Call Connected Successfully"),
    FAILED(-1, "Call Failed to Connect"),
    DROPPED(0, "Call Dropped Mid-session");

    private final int statusCode;
    private final String description;

    // Enum Constructor
    CallStatus(int statusCode, String description) {
        this.statusCode = statusCode;
        this.description = description;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getDescription() {
        return description;
    }

    // Convert string from log file to Enum safely
    public static CallStatus fromString(String statusStr) {
        for (CallStatus status : CallStatus.values()) {
            if (status.name().equalsIgnoreCase(statusStr)) {
                return status;
            }
        }
        return FAILED; // default fallback
    }
}
