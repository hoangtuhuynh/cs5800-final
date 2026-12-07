package org.cs5800.weatheralert.notify;

import org.cs5800.weatheralert.domain.WeatherAlert;

/**
 * Template Method: fixed pipeline validate → format → send.
 */
public abstract class AbstractNotificationSender {

    public final void deliver(WeatherAlert alert) {
        validate(alert);
        String formatted = format(alert);
        send(alert, formatted);
    }

    protected void validate(WeatherAlert alert) {
        if (alert == null) {
            throw new IllegalArgumentException("alert must not be null");
        }
        if (alert.getMessage() == null || alert.getMessage().isBlank()) {
            throw new IllegalArgumentException("alert message is required");
        }
        if (alert.getChannel() == null || alert.getChannel().isBlank()) {
            throw new IllegalArgumentException("alert channel is required");
        }
    }

    protected abstract String format(WeatherAlert alert);

    protected abstract void send(WeatherAlert alert, String formattedMessage);
}
