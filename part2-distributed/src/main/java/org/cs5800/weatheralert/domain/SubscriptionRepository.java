package org.cs5800.weatheralert.domain;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * In-memory subscription store (no external DB required for this project).
 */
@Repository
public class SubscriptionRepository {

    private final ConcurrentMap<String, Subscription> byId = new ConcurrentHashMap<>();

    public Subscription save(Subscription subscription) {
        byId.put(subscription.getId(), subscription);
        return subscription;
    }

    public List<Subscription> findAll() {
        return new ArrayList<>(byId.values());
    }

    public List<Subscription> findByCity(String city) {
        String needle = city.toLowerCase(Locale.ROOT);
        return byId.values().stream()
                .filter(s -> s.getCity().toLowerCase(Locale.ROOT).equals(needle))
                .toList();
    }

    public Optional<Subscription> findById(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public void clear() {
        byId.clear();
    }
}
