package org.cs5800.weatheralert.patterns;

/**
 * Observer pattern: listeners notified when temperature thresholds are evaluated.
 */
public interface TemperatureObserver {

    void onTemperatureEvaluated(TemperatureReading reading, boolean thresholdCrossed);
}
