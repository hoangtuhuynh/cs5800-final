package org.cs5800.weatheralert.domain;

import org.cs5800.weatheralert.api.dto.SubscriptionRequest;
import org.cs5800.weatheralert.api.dto.SubscriptionResponse;
import org.cs5800.weatheralert.config.AppSettings;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application service for subscription create/list.
 * Keeps REST controllers HTTP-only (mapping + status codes).
 */
@Service
public class SubscriptionService {

    private final SubscriptionRepository repository;
    private final AppSettings settings;

    public SubscriptionService(SubscriptionRepository repository, AppSettings settings) {
        this.repository = repository;
        this.settings = settings;
    }

    public SubscriptionResponse create(SubscriptionRequest request) {
        double min = request.getMinTempC() != null
                ? request.getMinTempC()
                : settings.getDefaultMinTempC();
        double max = request.getMaxTempC() != null
                ? request.getMaxTempC()
                : settings.getDefaultMaxTempC();

        Subscription subscription = Subscription.builder()
                .userId(request.getUserId())
                .city(request.getCity())
                .latitude(request.getLat())
                .longitude(request.getLon())
                .threshold(new Threshold(min, max))
                .channel(request.getChannel().toUpperCase())
                .build();

        return SubscriptionResponse.from(repository.save(subscription));
    }

    public List<SubscriptionResponse> list() {
        return repository.findAll().stream()
                .map(SubscriptionResponse::from)
                .toList();
    }
}
