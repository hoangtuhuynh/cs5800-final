package org.cs5800.weatheralert;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.cs5800.weatheralert.config.AppSettings;
import org.cs5800.weatheralert.domain.AlertFactory;
import org.cs5800.weatheralert.domain.AlertSeverity;
import org.cs5800.weatheralert.domain.Subscription;
import org.cs5800.weatheralert.domain.SubscriptionRepository;
import org.cs5800.weatheralert.domain.Threshold;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.cs5800.weatheralert.gateway.CachingWeatherProviderProxy;
import org.cs5800.weatheralert.gateway.OpenMeteoWeatherAdapter;
import org.cs5800.weatheralert.gateway.WeatherProvider;
import org.cs5800.weatheralert.gateway.WeatherSnapshot;
import org.cs5800.weatheralert.messaging.InMemoryMessageBroker;
import org.cs5800.weatheralert.messaging.NotificationAlertConsumer;
import org.cs5800.weatheralert.notify.ChannelNotificationSender;
import org.cs5800.weatheralert.notify.EmailChannel;
import org.cs5800.weatheralert.notify.NotificationChannelRegistry;
import org.cs5800.weatheralert.notify.PushChannel;
import org.cs5800.weatheralert.notify.SmsChannel;
import org.cs5800.weatheralert.patterns.AlertEvaluationService;
import org.cs5800.weatheralert.patterns.AlertOrchestratorFacade;
import org.cs5800.weatheralert.patterns.TemperatureThresholdObserver;
import org.cs5800.weatheralert.patterns.TemperatureThresholdSubject;

import java.time.Instant;
import java.util.List;

/**
 * Homework-style scripted demo that runs via the Facade without needing HTTP.
 * Attempts a live Open-Meteo call; falls back to sample data on failure.
 */
public final class WeatherAlertDriver {

    private WeatherAlertDriver() {
    }

    public static void main(String[] args) {
        System.out.println("=== Weather Alert Notification Hub — Driver Demo ===");
        System.out.println();

        AppSettings settings = new AppSettings(
                true, 0.0, 35.0, 60_000L,
                "weather.alerts", "weather.notifications", "alert.created");

        ObjectMapper mapper = new ObjectMapper();
        OpenMeteoWeatherAdapter adapter = new OpenMeteoWeatherAdapter(
                mapper, "https://api.open-meteo.com/v1/forecast");
        WeatherProvider liveOrFallback = wrapWithFallback(adapter);
        WeatherProvider provider = new CachingWeatherProviderProxy(liveOrFallback, settings.getWeatherCacheTtlMs());

        NotificationChannelRegistry registry = new NotificationChannelRegistry(
                List.of(new EmailChannel(), new SmsChannel(), new PushChannel()));
        ChannelNotificationSender sender = new ChannelNotificationSender(registry);
        NotificationAlertConsumer consumer = new NotificationAlertConsumer(sender);
        InMemoryMessageBroker broker = new InMemoryMessageBroker();
        broker.subscribe(consumer);

        SubscriptionRepository repository = new SubscriptionRepository();
        TemperatureThresholdSubject subject = new TemperatureThresholdSubject();
        TemperatureThresholdObserver observer = new TemperatureThresholdObserver();
        subject.attach(observer);

        AlertEvaluationService evaluation = new AlertEvaluationService(subject, broker);
        AlertOrchestratorFacade facade = new AlertOrchestratorFacade(
                provider, repository, evaluation);

        Subscription boston = Subscription.builder()
                .userId("user-42")
                .city("Boston")
                .latitude(42.3601)
                .longitude(-71.0589)
                .threshold(new Threshold(10.0, 20.0)) // narrow band so demo likely alerts
                .channel("EMAIL")
                .build();

        Subscription seattle = Subscription.builder()
                .userId("user-7")
                .city("Seattle")
                .latitude(47.6062)
                .longitude(-122.3321)
                .threshold(new Threshold(-5.0, 5.0))
                .channel("SMS")
                .build();

        repository.save(boston);
        repository.save(seattle);

        System.out.println("Subscriptions:");
        repository.findAll().forEach(s -> System.out.println("  - " + s));
        System.out.println();

        System.out.println("Checking Boston...");
        List<WeatherAlert> bostonAlerts = facade.checkCity("Boston");
        System.out.println("  Alerts published: " + bostonAlerts.size());
        bostonAlerts.forEach(a -> System.out.println("  -> " + a));
        System.out.println();

        System.out.println("Checking Seattle...");
        List<WeatherAlert> seattleAlerts = facade.checkCity("Seattle");
        System.out.println("  Alerts published: " + seattleAlerts.size());
        seattleAlerts.forEach(a -> System.out.println("  -> " + a));
        System.out.println();

        System.out.println("Factory Method sample:");
        WeatherAlert sample = AlertFactory.create(AlertSeverity.CRITICAL, "DemoCity", 45.0, "user-x", "PUSH");
        System.out.println("  " + sample);
        broker.publish(sample);
        System.out.println();

        System.out.println("Observer crossed readings: " + observer.getCrossedReadings().size());
        System.out.println("In-memory broker delivered: " + broker.getDelivered().size());
        System.out.println();
        System.out.println("=== Driver demo complete (demo-mode / in-memory broker) ===");
    }

    /**
     * Live Open-Meteo path with try/catch fallback to sample data.
     */
    static WeatherProvider wrapWithFallback(OpenMeteoWeatherAdapter adapter) {
        return (city, lat, lon) -> {
            try {
                WeatherSnapshot live = adapter.fetchCurrent(city, lat, lon);
                System.out.println("[Live API] " + city + " => " + live.temperatureC() + "°C");
                return live;
            } catch (Exception e) {
                System.out.println("[Fallback] Open-Meteo unavailable (" + e.getMessage()
                        + "); using sample data for " + city);
                double sampleTemp = "Boston".equalsIgnoreCase(city) ? 28.5 : 12.0;
                return new WeatherSnapshot(city, lat, lon, sampleTemp, Instant.now(), "sample-fallback");
            }
        };
    }
}
