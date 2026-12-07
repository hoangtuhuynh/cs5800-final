package org.cs5800.weatheralert.patterns;

/**
 * Event payload for Observer notifications.
 */
public record TemperatureReading(String city, double temperatureC) {
}
