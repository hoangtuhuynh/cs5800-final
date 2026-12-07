package org.cs5800.weatheralert.notify;

import org.cs5800.weatheralert.domain.WeatherAlert;

/**
 * Strategy pattern: different delivery channels for alerts.
 */
public interface NotificationChannel {

    String name();

    void send(WeatherAlert alert, String formattedMessage);
}
