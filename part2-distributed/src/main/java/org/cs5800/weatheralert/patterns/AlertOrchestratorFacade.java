package org.cs5800.weatheralert.patterns;

import org.cs5800.weatheralert.domain.Subscription;
import org.cs5800.weatheralert.domain.SubscriptionRepository;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.cs5800.weatheralert.gateway.WeatherProvider;
import org.cs5800.weatheralert.gateway.WeatherSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Facade pattern: coordinates fetch → evaluate/publish.
 * Evaluation/publish details live in {@link AlertEvaluationService}.
 */
@Service
public class AlertOrchestratorFacade {

    private static final Logger log = LoggerFactory.getLogger(AlertOrchestratorFacade.class);

    private final WeatherProvider weatherProvider;
    private final SubscriptionRepository subscriptionRepository;
    private final AlertEvaluationService evaluationService;

    public AlertOrchestratorFacade(
            @Qualifier("cachingWeatherProvider") WeatherProvider weatherProvider,
            SubscriptionRepository subscriptionRepository,
            AlertEvaluationService evaluationService) {
        this.weatherProvider = weatherProvider;
        this.subscriptionRepository = subscriptionRepository;
        this.evaluationService = evaluationService;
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

        return evaluationService.evaluateAndPublish(city, snapshot, subscriptions);
    }

    /**
     * Driver/demo helper: check using an explicit subscription (may also persist it).
     */
    public List<WeatherAlert> checkSubscription(Subscription subscription) {
        subscriptionRepository.save(subscription);
        return checkCity(subscription.getCity());
    }
}
