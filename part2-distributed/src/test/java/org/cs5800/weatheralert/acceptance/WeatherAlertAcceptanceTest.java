package org.cs5800.weatheralert.acceptance;

import org.cs5800.weatheralert.domain.Subscription;
import org.cs5800.weatheralert.domain.SubscriptionRepository;
import org.cs5800.weatheralert.domain.Threshold;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.cs5800.weatheralert.gateway.WeatherProvider;
import org.cs5800.weatheralert.gateway.WeatherSnapshot;
import org.cs5800.weatheralert.messaging.InMemoryMessageBroker;
import org.cs5800.weatheralert.messaging.NotificationAlertConsumer;
import org.cs5800.weatheralert.notify.ChannelNotificationSender;
import org.cs5800.weatheralert.notify.EmailChannel;
import org.cs5800.weatheralert.notify.NotificationChannel;
import org.cs5800.weatheralert.notify.NotificationChannelRegistry;
import org.cs5800.weatheralert.notify.PushChannel;
import org.cs5800.weatheralert.notify.SmsChannel;
import org.cs5800.weatheralert.patterns.AlertEvaluationService;
import org.cs5800.weatheralert.patterns.AlertOrchestratorFacade;
import org.cs5800.weatheralert.patterns.TemperatureThresholdObserver;
import org.cs5800.weatheralert.patterns.TemperatureThresholdSubject;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Acceptance: subscribe → check thresholds → message delivered to channel (demo-mode).
 */
class WeatherAlertAcceptanceTest {

    @Test
    void subscribeCheckAndDeliverInDemoMode() {
        List<String> deliveredMessages = new ArrayList<>();

        NotificationChannel capturingEmail = new NotificationChannel() {
            @Override
            public String name() {
                return "EMAIL";
            }

            @Override
            public void send(WeatherAlert alert, String formattedMessage) {
                deliveredMessages.add(formattedMessage);
            }
        };

        NotificationChannelRegistry registry = new NotificationChannelRegistry(
                List.of(capturingEmail, new SmsChannel(), new PushChannel()));
        ChannelNotificationSender sender = new ChannelNotificationSender(registry);
        NotificationAlertConsumer consumer = new NotificationAlertConsumer(sender);

        InMemoryMessageBroker broker = new InMemoryMessageBroker();
        broker.subscribe(consumer);

        WeatherProvider mockWeather = (city, lat, lon) ->
                new WeatherSnapshot(city, lat, lon, -10.0, Instant.now(), "mock");

        SubscriptionRepository repository = new SubscriptionRepository();
        TemperatureThresholdSubject subject = new TemperatureThresholdSubject();
        TemperatureThresholdObserver observer = new TemperatureThresholdObserver();
        subject.attach(observer);

        AlertEvaluationService evaluation = new AlertEvaluationService(subject, broker);
        AlertOrchestratorFacade facade = new AlertOrchestratorFacade(
                mockWeather, repository, evaluation);

        // 1) Subscribe
        Subscription sub = Subscription.builder()
                .userId("acceptance-user")
                .city("Minneapolis")
                .latitude(44.98)
                .longitude(-93.27)
                .threshold(new Threshold(0.0, 30.0))
                .channel("EMAIL")
                .build();
        repository.save(sub);
        assertEquals(1, repository.findAll().size());

        // 2) Check thresholds (temp -10 breaches min 0)
        List<WeatherAlert> alerts = facade.checkCity("Minneapolis");
        assertFalse(alerts.isEmpty());
        assertEquals(1, alerts.size());

        // 3) Message delivered to channel via in-memory broker
        assertEquals(1, broker.getDelivered().size());
        assertEquals(1, deliveredMessages.size());
        assertTrue(deliveredMessages.getFirst().contains("Minneapolis"));
        assertTrue(deliveredMessages.getFirst().contains("-10"));
        assertEquals(1, observer.getCrossedReadings().size());
    }

    @Test
    void withinThresholdDoesNotNotify() {
        List<String> deliveredMessages = new ArrayList<>();
        NotificationChannel email = new NotificationChannel() {
            @Override
            public String name() {
                return "EMAIL";
            }

            @Override
            public void send(WeatherAlert alert, String formattedMessage) {
                deliveredMessages.add(formattedMessage);
            }
        };

        InMemoryMessageBroker broker = new InMemoryMessageBroker();
        broker.subscribe(new NotificationAlertConsumer(
                new ChannelNotificationSender(new NotificationChannelRegistry(List.of(email)))));

        WeatherProvider mockWeather = (city, lat, lon) ->
                new WeatherSnapshot(city, lat, lon, 15.0, Instant.now(), "mock");

        SubscriptionRepository repository = new SubscriptionRepository();
        repository.save(Subscription.builder()
                .userId("u")
                .city("Calm")
                .latitude(1)
                .longitude(1)
                .threshold(new Threshold(0.0, 30.0))
                .channel("EMAIL")
                .build());

        AlertEvaluationService evaluation = new AlertEvaluationService(
                new TemperatureThresholdSubject(), broker);
        AlertOrchestratorFacade facade = new AlertOrchestratorFacade(
                mockWeather, repository, evaluation);

        assertTrue(facade.checkCity("Calm").isEmpty());
        assertTrue(deliveredMessages.isEmpty());
        assertTrue(broker.getDelivered().isEmpty());
    }
}
