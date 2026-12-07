package org.cs5800.weatheralert.api.dto;

import org.cs5800.weatheralert.domain.Subscription;

public record SubscriptionResponse(
        String id,
        String userId,
        String city,
        double lat,
        double lon,
        double minTempC,
        double maxTempC,
        String channel
) {
    public static SubscriptionResponse from(Subscription s) {
        return new SubscriptionResponse(
                s.getId(),
                s.getUserId(),
                s.getCity(),
                s.getLatitude(),
                s.getLongitude(),
                s.getThreshold().getMinTempC(),
                s.getThreshold().getMaxTempC(),
                s.getChannel());
    }
}
