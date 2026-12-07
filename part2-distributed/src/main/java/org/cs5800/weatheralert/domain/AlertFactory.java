package org.cs5800.weatheralert.domain;

/**
 * Factory Method: creates WeatherAlert instances for a given severity.
 */
public final class AlertFactory {

    private AlertFactory() {
    }

    public static WeatherAlert create(AlertSeverity severity, String city, double temperatureC,
                                      String userId, String channel) {
        String message = switch (severity) {
            case CRITICAL -> "CRITICAL: Extreme temperature " + temperatureC + "°C in " + city;
            case WARNING -> "WARNING: Temperature " + temperatureC + "°C outside safe range in " + city;
            case INFO -> "INFO: Temperature notice " + temperatureC + "°C for " + city;
        };

        return WeatherAlert.builder()
                .severity(severity)
                .city(city)
                .temperatureC(temperatureC)
                .message(message)
                .userId(userId)
                .channel(channel)
                .build();
    }

    public static WeatherAlert createForThreshold(Threshold threshold, String city, double temperatureC,
                                                  String userId, String channel) {
        AlertSeverity severity = threshold.severityFor(temperatureC);
        return create(severity, city, temperatureC, userId, channel);
    }
}
