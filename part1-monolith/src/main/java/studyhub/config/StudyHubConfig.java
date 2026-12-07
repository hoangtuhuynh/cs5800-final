package studyhub.config;

/**
 * Singleton — campus-wide configuration (name, currency, capacity rules).
 */
public final class StudyHubConfig {

    private static volatile StudyHubConfig instance;

    private final String campusName;
    private final String currency;
    private final int defaultQuietCapacity;
    private final int defaultGroupCapacity;
    private final int defaultMultimediaCapacity;
    private final double baseHourlyRate;

    private StudyHubConfig() {
        this.campusName = "CS5800 University";
        this.currency = "USD";
        this.defaultQuietCapacity = 1;
        this.defaultGroupCapacity = 8;
        this.defaultMultimediaCapacity = 6;
        this.baseHourlyRate = 10.0;
    }

    public static StudyHubConfig getInstance() {
        if (instance == null) {
            synchronized (StudyHubConfig.class) {
                if (instance == null) {
                    instance = new StudyHubConfig();
                }
            }
        }
        return instance;
    }

    /** Test-only reset so unit tests can assert singleton identity cleanly. */
    static void resetForTests() {
        synchronized (StudyHubConfig.class) {
            instance = null;
        }
    }

    public String getCampusName() {
        return campusName;
    }

    public String getCurrency() {
        return currency;
    }

    public int getDefaultQuietCapacity() {
        return defaultQuietCapacity;
    }

    public int getDefaultGroupCapacity() {
        return defaultGroupCapacity;
    }

    public int getDefaultMultimediaCapacity() {
        return defaultMultimediaCapacity;
    }

    public double getBaseHourlyRate() {
        return baseHourlyRate;
    }

    @Override
    public String toString() {
        return "StudyHubConfig{campus='" + campusName + "', currency=" + currency
                + ", baseHourlyRate=" + baseHourlyRate + "}";
    }
}
