package org.cs5800.weatheralert.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Singleton pattern: Spring singleton bean holding default threshold settings
 * and messaging mode flags for the Weather Alert Hub.
 */
@Component
public class AppSettings {

    private final boolean demoMode;
    private final double defaultMinTempC;
    private final double defaultMaxTempC;
    private final long weatherCacheTtlMs;
    private final String rabbitExchange;
    private final String rabbitQueue;
    private final String rabbitRoutingKey;

    public AppSettings(
            @Value("${app.demo-mode:true}") boolean demoMode,
            @Value("${app.thresholds.default-min-temp-c:0.0}") double defaultMinTempC,
            @Value("${app.thresholds.default-max-temp-c:35.0}") double defaultMaxTempC,
            @Value("${app.weather.cache-ttl-ms:60000}") long weatherCacheTtlMs,
            @Value("${app.rabbit.exchange:weather.alerts}") String rabbitExchange,
            @Value("${app.rabbit.queue:weather.notifications}") String rabbitQueue,
            @Value("${app.rabbit.routing-key:alert.created}") String rabbitRoutingKey) {
        this.demoMode = demoMode;
        this.defaultMinTempC = defaultMinTempC;
        this.defaultMaxTempC = defaultMaxTempC;
        this.weatherCacheTtlMs = weatherCacheTtlMs;
        this.rabbitExchange = rabbitExchange;
        this.rabbitQueue = rabbitQueue;
        this.rabbitRoutingKey = rabbitRoutingKey;
    }

    public boolean isDemoMode() {
        return demoMode;
    }

    public double getDefaultMinTempC() {
        return defaultMinTempC;
    }

    public double getDefaultMaxTempC() {
        return defaultMaxTempC;
    }

    public long getWeatherCacheTtlMs() {
        return weatherCacheTtlMs;
    }

    public String getRabbitExchange() {
        return rabbitExchange;
    }

    public String getRabbitQueue() {
        return rabbitQueue;
    }

    public String getRabbitRoutingKey() {
        return rabbitRoutingKey;
    }
}
