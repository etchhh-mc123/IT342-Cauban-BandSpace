package edu.cit.cauban.bandspace.features.auth.config;

public class SystemSettingsManager {
    private static volatile SystemSettingsManager instance;

    public final int MAX_BAND_NAME_LENGTH = 100;
    public final String APP_VERSION = "1.0.0-BETA";

    private SystemSettingsManager() {
        System.out.println("BandSpace Settings: Global instance initialized.");
    }

    public static synchronized SystemSettingsManager getInstance() {
        if (instance == null) {
            instance = new SystemSettingsManager();
        }
        return instance;
    }
}