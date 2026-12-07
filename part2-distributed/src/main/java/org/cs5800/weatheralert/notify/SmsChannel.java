package org.cs5800.weatheralert.notify;

import org.cs5800.weatheralert.domain.WeatherAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Strategy: console-logged SMS delivery.
 */
@Component
public class SmsChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(SmsChannel.class);

    @Override
    public String name() {
        return "SMS";
    }

    @Override
    public void send(WeatherAlert alert, String formattedMessage) {
        log.info("[SMS] to user={} | {}", alert.getUserId(), formattedMessage);
        System.out.println("[SMS] to user=" + alert.getUserId() + " | " + formattedMessage);
    }
}
