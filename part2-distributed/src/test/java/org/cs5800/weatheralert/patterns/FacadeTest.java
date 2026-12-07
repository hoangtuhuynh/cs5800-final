package org.cs5800.weatheralert.patterns;

import org.cs5800.weatheralert.domain.Subscription;
import org.cs5800.weatheralert.domain.SubscriptionRepository;
import org.cs5800.weatheralert.domain.Threshold;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.cs5800.weatheralert.gateway.WeatherProvider;
import org.cs5800.weatheralert.gateway.WeatherSnapshot;
import org.cs5800.weatheralert.messaging.InMemoryMessageBroker;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FacadeTest {

    @Test
    void checkCityFetchesEvaluatesAndPublishes() {
        WeatherProvider provider = (city, lat, lon) ->
                new WeatherSnapshot(city, lat, lon, 40.0, Instant.now(), "mock");

        SubscriptionRepository repo = new SubscriptionRepository();
        repo.save(Subscription.builder()
                .userId("u1")
                .city("Phoenix")
                .latitude(33.4)
                .longitude(-112.0)
                .threshold(new Threshold(0.0, 35.0))
                .channel("EMAIL")
                .build());

        TemperatureThresholdSubject subject = new TemperatureThresholdSubject();
        TemperatureThresholdObserver observer = new TemperatureThresholdObserver();
        subject.attach(observer);

        InMemoryMessageBroker broker = new InMemoryMessageBroker();
        AlertOrchestratorFacade facade = new AlertOrchestratorFacade(
                provider, repo, subject, broker);

        List<WeatherAlert> alerts = facade.checkCity("Phoenix");

        assertEquals(1, alerts.size());
        assertEquals(1, broker.getDelivered().size());
        assertEquals(1, observer.getCrossedReadings().size());
        assertEquals("Phoenix", alerts.getFirst().getCity());
    }

    @Test
    void checkCityWithNoSubscriptionsPublishesNothing() {
        WeatherProvider provider = (city, lat, lon) -> {
            throw new AssertionError("should not fetch when no subscriptions");
        };
        AlertOrchestratorFacade facade = new AlertOrchestratorFacade(
                provider, new SubscriptionRepository(),
                new TemperatureThresholdSubject(), new InMemoryMessageBroker());

        assertTrue(facade.checkCity("Nowhere").isEmpty());
    }
}
