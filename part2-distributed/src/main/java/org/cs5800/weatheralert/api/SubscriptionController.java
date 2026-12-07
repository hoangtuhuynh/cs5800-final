package org.cs5800.weatheralert.api;

import jakarta.validation.Valid;
import org.cs5800.weatheralert.api.dto.SubscriptionRequest;
import org.cs5800.weatheralert.api.dto.SubscriptionResponse;
import org.cs5800.weatheralert.config.AppSettings;
import org.cs5800.weatheralert.domain.Subscription;
import org.cs5800.weatheralert.domain.SubscriptionRepository;
import org.cs5800.weatheralert.domain.Threshold;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionRepository repository;
    private final AppSettings settings;

    public SubscriptionController(SubscriptionRepository repository, AppSettings settings) {
        this.repository = repository;
        this.settings = settings;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse create(@Valid @RequestBody SubscriptionRequest request) {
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

    @GetMapping
    public List<SubscriptionResponse> list() {
        return repository.findAll().stream()
                .map(SubscriptionResponse::from)
                .toList();
    }
}
