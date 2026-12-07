package org.cs5800.weatheralert.notify;

import org.cs5800.weatheralert.domain.AlertSeverity;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrategyChannelTest {

    private final List<String> sent = new ArrayList<>();
    private NotificationChannelRegistry registry;
    private ChannelNotificationSender sender;

    @BeforeEach
    void setUp() {
        sent.clear();
        NotificationChannel email = new NotificationChannel() {
            @Override
            public String name() {
                return "EMAIL";
            }

            @Override
            public void send(WeatherAlert alert, String formattedMessage) {
                sent.add("EMAIL:" + formattedMessage);
            }
        };
        NotificationChannel sms = new NotificationChannel() {
            @Override
            public String name() {
                return "SMS";
            }

            @Override
            public void send(WeatherAlert alert, String formattedMessage) {
                sent.add("SMS:" + formattedMessage);
            }
        };
        NotificationChannel push = new NotificationChannel() {
            @Override
            public String name() {
                return "PUSH";
            }

            @Override
            public void send(WeatherAlert alert, String formattedMessage) {
                sent.add("PUSH:" + formattedMessage);
            }
        };
        registry = new NotificationChannelRegistry(List.of(email, sms, push));
        sender = new ChannelNotificationSender(registry);
    }

    @Test
    void routesToEmailStrategy() {
        WeatherAlert alert = WeatherAlert.builder()
                .severity(AlertSeverity.INFO)
                .city("Miami")
                .temperatureC(30)
                .message("Warm day")
                .channel("EMAIL")
                .userId("u")
                .build();

        sender.deliver(alert);
        assertEquals(1, sent.size());
        assertTrue(sent.getFirst().startsWith("EMAIL:"));
        assertTrue(sent.getFirst().contains("Miami"));
    }

    @Test
    void routesToSmsAndPush() {
        sender.deliver(alert("SMS"));
        sender.deliver(alert("PUSH"));
        assertEquals(2, sent.size());
        assertTrue(sent.get(0).startsWith("SMS:"));
        assertTrue(sent.get(1).startsWith("PUSH:"));
    }

    @Test
    void unknownChannelFailsValidationPath() {
        assertThrows(IllegalArgumentException.class, () ->
                sender.deliver(alert("FAX")));
    }

    private static WeatherAlert alert(String channel) {
        return WeatherAlert.builder()
                .severity(AlertSeverity.WARNING)
                .city("X")
                .temperatureC(1)
                .message("m")
                .channel(channel)
                .userId("u")
                .build();
    }
}
