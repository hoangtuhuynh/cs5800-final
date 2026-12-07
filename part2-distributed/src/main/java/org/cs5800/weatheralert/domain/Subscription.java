package org.cs5800.weatheralert.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * User subscription to city weather alerts. Uses Builder pattern.
 */
public final class Subscription {

    private final String id;
    private final String userId;
    private final String city;
    private final double latitude;
    private final double longitude;
    private final Threshold threshold;
    private final String channel;

    private Subscription(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.city = builder.city;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.threshold = builder.threshold;
        this.channel = builder.channel;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getCity() {
        return city;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public Threshold getThreshold() {
        return threshold;
    }

    public String getChannel() {
        return channel;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String id = UUID.randomUUID().toString();
        private String userId;
        private String city;
        private double latitude;
        private double longitude;
        private Threshold threshold;
        private String channel = "EMAIL";

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder latitude(double latitude) {
            this.latitude = latitude;
            return this;
        }

        public Builder longitude(double longitude) {
            this.longitude = longitude;
            return this;
        }

        public Builder threshold(Threshold threshold) {
            this.threshold = threshold;
            return this;
        }

        public Builder minTempC(double minTempC) {
            ensureThreshold().min = minTempC;
            return this;
        }

        public Builder maxTempC(double maxTempC) {
            ensureThreshold().max = maxTempC;
            return this;
        }

        public Builder channel(String channel) {
            this.channel = channel;
            return this;
        }

        private MutableThreshold ensureThreshold() {
            if (thresholdHolder == null) {
                thresholdHolder = new MutableThreshold();
            }
            return thresholdHolder;
        }

        private MutableThreshold thresholdHolder;

        public Subscription build() {
            Objects.requireNonNull(userId, "userId is required");
            Objects.requireNonNull(city, "city is required");
            if (threshold == null) {
                if (thresholdHolder == null) {
                    throw new IllegalStateException("threshold is required");
                }
                threshold = new Threshold(thresholdHolder.min, thresholdHolder.max);
            }
            Objects.requireNonNull(channel, "channel is required");
            return new Subscription(this);
        }

        private static final class MutableThreshold {
            double min = 0.0;
            double max = 35.0;
        }
    }

    @Override
    public String toString() {
        return "Subscription{id='" + id + "', userId='" + userId
                + "', city='" + city + "', channel='" + channel + "'}";
    }
}
