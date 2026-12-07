package org.cs5800.weatheralert.notify;

import org.cs5800.weatheralert.domain.WeatherAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Strategy: console-logged push delivery.
 */
@Component
public class PushChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(PushChannel.class);

    @Override
    public String name() {
        return "PUSH";
    }

    @Override
    public void send(WeatherAlert alert, String formattedMessage) {
        log.info("[PUSH] to user={} | {}", alert.getUserId(), formattedMessage);
        System.out.println("[PUSH] to user=" + alert.getUserId() + " | " + formattedMessage);
    }
}
