package org.cs5800.weatheralert.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlertFactoryTest {

    @Test
    void createCriticalAlert() {
        WeatherAlert alert = AlertFactory.create(
                AlertSeverity.CRITICAL, "Chicago", 42.0, "u1", "EMAIL");

        assertEquals(AlertSeverity.CRITICAL, alert.getSeverity());
        assertEquals("Chicago", alert.getCity());
        assertEquals(42.0, alert.getTemperatureC());
        assertEquals("u1", alert.getUserId());
        assertEquals("EMAIL", alert.getChannel());
        assertTrue(alert.getMessage().contains("CRITICAL"));
    }

    @Test
    void createForThresholdUsesSeverityBands() {
        Threshold threshold = new Threshold(0.0, 30.0);

        WeatherAlert warning = AlertFactory.createForThreshold(
                threshold, "Austin", 34.0, "u2", "SMS");
        assertEquals(AlertSeverity.WARNING, warning.getSeverity());

        WeatherAlert critical = AlertFactory.createForThreshold(
                threshold, "Austin", 45.0, "u2", "SMS");
        assertEquals(AlertSeverity.CRITICAL, critical.getSeverity());
    }
}
