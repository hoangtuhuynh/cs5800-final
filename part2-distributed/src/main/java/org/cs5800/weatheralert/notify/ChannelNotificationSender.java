package org.cs5800.weatheralert.notify;

import org.cs5800.weatheralert.domain.WeatherAlert;
import org.springframework.stereotype.Component;

/**
 * Concrete Template Method sender that delegates to a Strategy channel.
 */
@Component
public class ChannelNotificationSender extends AbstractNotificationSender {

    private final NotificationChannelRegistry registry;

    public ChannelNotificationSender(NotificationChannelRegistry registry) {
        this.registry = registry;
    }

    @Override
    protected String format(WeatherAlert alert) {
        return "[" + alert.getSeverity() + "] " + alert.getCity()
                + " @ " + alert.getTemperatureC() + "°C — " + alert.getMessage();
    }

    @Override
    protected void send(WeatherAlert alert, String formattedMessage) {
        NotificationChannel channel = registry.resolve(alert.getChannel());
        channel.send(alert, formattedMessage);
    }
}
