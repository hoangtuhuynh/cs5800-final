package org.cs5800.weatheralert.domain;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain alert produced when a threshold is breached. Uses Builder pattern.
 */
@JsonDeserialize(builder = WeatherAlert.Builder.class)
public final class WeatherAlert {

    private final String id;
    private final AlertSeverity severity;
    private final String city;
    private final double temperatureC;
    private final String message;
    private final String channel;
    private final String userId;
    private final Instant createdAt;

    private WeatherAlert(Builder builder) {
        this.id = builder.id;
        this.severity = builder.severity;
        this.city = builder.city;
        this.temperatureC = builder.temperatureC;
        this.message = builder.message;
        this.channel = builder.channel;
        this.userId = builder.userId;
        this.createdAt = builder.createdAt;
    }

    public String getId() {
        return id;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getCity() {
        return city;
    }

    public double getTemperatureC() {
        return temperatureC;
    }

    public String getMessage() {
        return message;
    }

    public String getChannel() {
        return channel;
    }

    public String getUserId() {
        return userId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static final class Builder {
        private String id = UUID.randomUUID().toString();
        private AlertSeverity severity = AlertSeverity.INFO;
        private String city;
        private double temperatureC;
        private String message;
        private String channel = "EMAIL";
        private String userId;
        private Instant createdAt = Instant.now();

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder severity(AlertSeverity severity) {
            this.severity = severity;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder temperatureC(double temperatureC) {
            this.temperatureC = temperatureC;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder channel(String channel) {
            this.channel = channel;
            return this;
        }

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public WeatherAlert build() {
            Objects.requireNonNull(city, "city is required");
            Objects.requireNonNull(severity, "severity is required");
            Objects.requireNonNull(message, "message is required");
            return new WeatherAlert(this);
        }
    }

    @Override
    public String toString() {
        return "WeatherAlert{id='" + id + "', severity=" + severity
                + ", city='" + city + "', temperatureC=" + temperatureC
                + ", channel='" + channel + "', userId='" + userId + "'}";
    }
}
