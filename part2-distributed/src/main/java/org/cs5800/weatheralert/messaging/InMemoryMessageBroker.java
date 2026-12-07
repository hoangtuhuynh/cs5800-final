package org.cs5800.weatheralert.messaging;

import org.cs5800.weatheralert.domain.WeatherAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Demo-mode broker: implements AlertPublisher without requiring RabbitMQ.
 * Subscribed AlertConsumers (e.g. NotificationAlertConsumer) receive alerts synchronously.
 */
public class InMemoryMessageBroker implements AlertPublisher {

    private static final Logger log = LoggerFactory.getLogger(InMemoryMessageBroker.class);

    private final List<WeatherAlert> delivered = new CopyOnWriteArrayList<>();
    private final List<AlertConsumer> subscribers = new CopyOnWriteArrayList<>();

    public void subscribe(AlertConsumer consumer) {
        subscribers.add(consumer);
    }

    @Override
    public void publish(WeatherAlert alert) {
        log.info("[InMemoryBroker] publishing alert id={} city={} severity={}",
                alert.getId(), alert.getCity(), alert.getSeverity());
        delivered.add(alert);
        for (AlertConsumer subscriber : subscribers) {
            subscriber.onAlert(alert);
        }
    }

    public List<WeatherAlert> getDelivered() {
        return new ArrayList<>(delivered);
    }

    public void clear() {
        delivered.clear();
    }
}
