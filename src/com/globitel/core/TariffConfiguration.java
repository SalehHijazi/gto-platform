package com.globitel.core;

/**
 * Provides global billing rate configuration for the GTO platform.
 *
 * <p>Implemented as an eager Singleton: the single instance is created at
 * class-load time, which is inherently thread-safe under the JVM specification.
 * In a production environment, the constructor would load rates from a database
 * or external configuration file.</p>
 */
public class TariffConfiguration {

    private static final TariffConfiguration instance = new TariffConfiguration();

    private final double voiceRatePerMinute = 0.05; // $0.05 per minute
    private final double dataRatePerMb      = 0.02; // $0.02 per MB

    private TariffConfiguration() {}

    public static TariffConfiguration getInstance() {
        return instance;
    }

    public double getVoiceRatePerMinute() { return voiceRatePerMinute; }
    public double getDataRatePerMb()      { return dataRatePerMb; }
}
