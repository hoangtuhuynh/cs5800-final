package org.cs5800.weatheralert.gateway;

import java.time.Instant;

/**
 * Normalized weather reading from any WeatherProvider.
 */
public record WeatherSnapshot(
        String city,
        double latitude,
        double longitude,
        double temperatureC,
        Instant observedAt,
        String source
) {
}
