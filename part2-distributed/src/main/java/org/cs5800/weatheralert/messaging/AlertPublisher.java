package org.cs5800.weatheralert.messaging;

import org.cs5800.weatheralert.domain.WeatherAlert;

/**
 * Publishes weather alerts to a message broker (RabbitMQ or in-memory).
 */
public interface AlertPublisher {

    void publish(WeatherAlert alert);
}
