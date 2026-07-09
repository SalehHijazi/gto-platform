package com.globitel.core;

/**
 * Demonstrates: Singleton Class
 */
public class TariffConfiguration {
    
    // The single instance
    private static TariffConfiguration instance;

    // Billing rates
    private final double voiceRatePerMinute = 0.05; // $0.05 per min
    private final double dataRatePerMb = 0.02;      // $0.02 per MB

    // Private constructor prevents instantiation from outside
    private TariffConfiguration() {
        // Load from DB or file in a real app
    }

    // Public method to get the single instance
    public static TariffConfiguration getInstance() {
        if (instance == null) {
            instance = new TariffConfiguration();
        }
        return instance;
    }

    public double getVoiceRatePerMinute() {
        return voiceRatePerMinute;
    }

    public double getDataRatePerMb() {
        return dataRatePerMb;
    }
}
