package org.cs5800.weatheralert.notify;

import org.cs5800.weatheralert.domain.WeatherAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Strategy: console-logged email delivery.
 */
@Component
public class EmailChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(EmailChannel.class);

    @Override
    public String name() {
        return "EMAIL";
    }

    @Override
    public void send(WeatherAlert alert, String formattedMessage) {
        log.info("[EMAIL] to user={} | {}", alert.getUserId(), formattedMessage);
        System.out.println("[EMAIL] to user=" + alert.getUserId() + " | " + formattedMessage);
    }
}
