package org.cs5800.weatheralert.patterns;

import org.cs5800.weatheralert.domain.Threshold;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Subject that notifies TemperatureObservers when a threshold is crossed.
 */
@Component
public class TemperatureThresholdSubject {

    private final List<TemperatureObserver> observers = new CopyOnWriteArrayList<>();

    public void attach(TemperatureObserver observer) {
        observers.add(observer);
    }

    public void detach(TemperatureObserver observer) {
        observers.remove(observer);
    }

    public boolean evaluateAndNotify(String city, double temperatureC, Threshold threshold) {
        boolean crossed = threshold.isBreached(temperatureC);
        TemperatureReading reading = new TemperatureReading(city, temperatureC);
        for (TemperatureObserver observer : observers) {
            observer.onTemperatureEvaluated(reading, crossed);
        }
        return crossed;
    }

    public List<TemperatureObserver> getObservers() {
        return new ArrayList<>(observers);
    }
}
