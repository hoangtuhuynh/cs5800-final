package org.cs5800.weatheralert.patterns;

import org.cs5800.weatheralert.domain.AlertFactory;
import org.cs5800.weatheralert.domain.Subscription;
import org.cs5800.weatheralert.domain.SubscriptionRepository;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.cs5800.weatheralert.gateway.WeatherProvider;
import org.cs5800.weatheralert.gateway.WeatherSnapshot;
import org.cs5800.weatheralert.messaging.AlertPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Facade pattern: coordinates fetch → evaluate (Observer) → create alert → publish.
 */
@Service
public class AlertOrchestratorFacade {

    private static final Logger log = LoggerFactory.getLogger(AlertOrchestratorFacade.class);

    private final WeatherProvider weatherProvider;
    private final SubscriptionRepository subscriptionRepository;
    private final TemperatureThresholdSubject thresholdSubject;
    private final AlertPublisher alertPublisher;

    public AlertOrchestratorFacade(
            @Qualifier("cachingWeatherProvider") WeatherProvider weatherProvider,
            SubscriptionRepository subscriptionRepository,
            TemperatureThresholdSubject thresholdSubject,
            AlertPublisher alertPublisher) {
        this.weatherProvider = weatherProvider;
        this.subscriptionRepository = subscriptionRepository;
        this.thresholdSubject = thresholdSubject;
        this.alertPublisher = alertPublisher;
    }

    /**
     * Checks weather for a city against all subscriptions; publishes alerts when needed.
     */
    public List<WeatherAlert> checkCity(String city) {
        List<Subscription> subscriptions = subscriptionRepository.findByCity(city);
        if (subscriptions.isEmpty()) {
            log.info("No subscriptions for city={}", city);
            return List.of();
        }

        Subscription first = subscriptions.getFirst();
        WeatherSnapshot snapshot = weatherProvider.fetchCurrent(
                city, first.getLatitude(), first.getLongitude());
        log.info("Fetched weather for city={} temp={}°C source={}",
                city, snapshot.temperatureC(), snapshot.source());

        List<WeatherAlert> published = new ArrayList<>();
        for (Subscription sub : subscriptions) {
            boolean crossed = thresholdSubject.evaluateAndNotify(
                    city, snapshot.temperatureC(), sub.getThreshold());
            if (crossed) {
                WeatherAlert alert = AlertFactory.createForThreshold(
                        sub.getThreshold(),
                        city,
                        snapshot.temperatureC(),
                        sub.getUserId(),
                        sub.getChannel());
                alertPublisher.publish(alert);
                published.add(alert);
            }
        }
        return published;
    }

    /**
     * Driver/demo helper: check using an explicit subscription (may also persist it).
     */
    public List<WeatherAlert> checkSubscription(Subscription subscription) {
        subscriptionRepository.save(subscription);
        return checkCity(subscription.getCity());
    }
}
