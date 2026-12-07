package org.cs5800.weatheralert.patterns;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Concrete Observer: records threshold-cross events (and logs them).
 */
@Component
public class TemperatureThresholdObserver implements TemperatureObserver {

    private static final Logger log = LoggerFactory.getLogger(TemperatureThresholdObserver.class);

    private final List<TemperatureReading> crossedReadings = new CopyOnWriteArrayList<>();

    @Override
    public void onTemperatureEvaluated(TemperatureReading reading, boolean thresholdCrossed) {
        if (thresholdCrossed) {
            log.info("[Observer] threshold crossed for city={} temp={}°C",
                    reading.city(), reading.temperatureC());
            crossedReadings.add(reading);
        }
    }

    public List<TemperatureReading> getCrossedReadings() {
        return new ArrayList<>(crossedReadings);
    }

    public void clear() {
        crossedReadings.clear();
    }
}
