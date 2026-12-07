package org.cs5800.weatheralert.patterns;

import org.cs5800.weatheralert.domain.Threshold;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObserverTest {

    @Test
    void notifiesObserverWhenThresholdCrossed() {
        TemperatureThresholdSubject subject = new TemperatureThresholdSubject();
        TemperatureThresholdObserver observer = new TemperatureThresholdObserver();
        subject.attach(observer);

        Threshold threshold = new Threshold(0.0, 25.0);
        boolean crossed = subject.evaluateAndNotify("Chicago", 30.0, threshold);

        assertTrue(crossed);
        assertEquals(1, observer.getCrossedReadings().size());
        assertEquals("Chicago", observer.getCrossedReadings().getFirst().city());
        assertEquals(30.0, observer.getCrossedReadings().getFirst().temperatureC());
    }

    @Test
    void doesNotRecordWhenWithinRange() {
        TemperatureThresholdSubject subject = new TemperatureThresholdSubject();
        TemperatureThresholdObserver observer = new TemperatureThresholdObserver();
        subject.attach(observer);

        boolean crossed = subject.evaluateAndNotify("Chicago", 15.0, new Threshold(0.0, 25.0));

        assertFalse(crossed);
        assertTrue(observer.getCrossedReadings().isEmpty());
    }
}
