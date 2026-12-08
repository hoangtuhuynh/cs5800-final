package org.cs5800.weatheralert.patterns;

import org.cs5800.weatheralert.domain.AlertFactory;
import org.cs5800.weatheralert.domain.Subscription;
import org.cs5800.weatheralert.domain.WeatherAlert;
import org.cs5800.weatheralert.gateway.WeatherSnapshot;
import org.cs5800.weatheralert.messaging.AlertPublisher;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates subscriptions against a weather snapshot and publishes alerts.
 * Extracted from AlertOrchestratorFacade so fetch vs evaluate/publish stay separated.
 */
@Service
public class AlertEvaluationService {

    private final TemperatureThresholdSubject thresholdSubject;
    private final AlertPublisher alertPublisher;

    public AlertEvaluationService(TemperatureThresholdSubject thresholdSubject,
                                  AlertPublisher alertPublisher) {
        this.thresholdSubject = thresholdSubject;
        this.alertPublisher = alertPublisher;
    }

    public List<WeatherAlert> evaluateAndPublish(String city,
                                                 WeatherSnapshot snapshot,
                                                 List<Subscription> subscriptions) {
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
}
