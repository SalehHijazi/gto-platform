package com.globitel.model;

/**
 * Defines the billing contract for any chargeable event in the system.
 * Any class that represents a billable usage record must implement this
 * interface and provide its own cost calculation logic.
 */
public interface Billable {
    double calculateCost();
}
