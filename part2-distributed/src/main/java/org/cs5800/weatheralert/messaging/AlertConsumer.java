package org.cs5800.weatheralert.messaging;

import org.cs5800.weatheralert.domain.WeatherAlert;

/**
 * Consumes weather alerts from a message broker.
 */
public interface AlertConsumer {

    void onAlert(WeatherAlert alert);

    /** Starts listening when applicable (no-op for in-memory sync delivery). */
    default void start() {
    }
}
