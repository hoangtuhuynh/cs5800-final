package org.cs5800.weatheralert.api.dto;

import org.cs5800.weatheralert.domain.WeatherAlert;

import java.util.List;

public record AlertCheckResponse(
        String city,
        int alertsPublished,
        List<AlertSummary> alerts
) {
    public record AlertSummary(String id, String severity, String userId, String channel, String message) {
        public static AlertSummary from(WeatherAlert a) {
            return new AlertSummary(
                    a.getId(),
                    a.getSeverity().name(),
                    a.getUserId(),
                    a.getChannel(),
                    a.getMessage());
        }
    }

    public static AlertCheckResponse from(String city, List<WeatherAlert> alerts) {
        return new AlertCheckResponse(
                city,
                alerts.size(),
                alerts.stream().map(AlertSummary::from).toList());
    }
}
