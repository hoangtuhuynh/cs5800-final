package org.cs5800.weatheralert.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BuilderTest {

    @Test
    void weatherAlertBuilderAssemblesAllFields() {
        WeatherAlert alert = WeatherAlert.builder()
                .severity(AlertSeverity.WARNING)
                .city("Denver")
                .temperatureC(-5.0)
                .message("Cold snap")
                .channel("PUSH")
                .userId("builder-user")
                .build();

        assertEquals(AlertSeverity.WARNING, alert.getSeverity());
        assertEquals("Denver", alert.getCity());
        assertEquals(-5.0, alert.getTemperatureC());
        assertEquals("Cold snap", alert.getMessage());
        assertEquals("PUSH", alert.getChannel());
        assertEquals("builder-user", alert.getUserId());
    }

    @Test
    void subscriptionBuilderRequiresUserAndCity() {
        assertThrows(NullPointerException.class, () ->
                Subscription.builder()
                        .city("X")
                        .threshold(new Threshold(0, 10))
                        .build());
    }

    @Test
    void subscriptionBuilderWithMinMaxHelpers() {
        Subscription sub = Subscription.builder()
                .userId("u")
                .city("Portland")
                .latitude(45.5)
                .longitude(-122.6)
                .minTempC(5.0)
                .maxTempC(25.0)
                .channel("EMAIL")
                .build();

        assertEquals(5.0, sub.getThreshold().getMinTempC());
        assertEquals(25.0, sub.getThreshold().getMaxTempC());
        assertEquals("Portland", sub.getCity());
    }
}
