package org.cs5800.weatheralert.messaging;

import org.cs5800.weatheralert.domain.WeatherAlert;
import org.cs5800.weatheralert.notify.ChannelNotificationSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Consumer that delivers alerts via the Strategy + Template Method notification stack.
 */
public class NotificationAlertConsumer implements AlertConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationAlertConsumer.class);

    private final ChannelNotificationSender sender;

    public NotificationAlertConsumer(ChannelNotificationSender sender) {
        this.sender = sender;
    }

    @Override
    public void onAlert(WeatherAlert alert) {
        log.info("[Consumer] received alert id={} channel={}", alert.getId(), alert.getChannel());
        sender.deliver(alert);
    }
}
