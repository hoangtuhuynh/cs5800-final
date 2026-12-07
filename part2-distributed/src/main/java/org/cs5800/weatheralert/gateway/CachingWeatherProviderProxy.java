package org.cs5800.weatheralert.gateway;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Proxy pattern: caches WeatherProvider responses for a configurable TTL.
 */
public class CachingWeatherProviderProxy implements WeatherProvider {

    private final WeatherProvider delegate;
    private final long ttlMillis;
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public CachingWeatherProviderProxy(WeatherProvider delegate, long ttlMillis) {
        this.delegate = delegate;
        this.ttlMillis = ttlMillis;
    }

    @Override
    public WeatherSnapshot fetchCurrent(String city, double latitude, double longitude) {
        String key = cacheKey(city, latitude, longitude);
        CacheEntry entry = cache.get(key);
        Instant now = Instant.now();
        if (entry != null && now.toEpochMilli() - entry.storedAt.toEpochMilli() < ttlMillis) {
            return entry.snapshot;
        }
        WeatherSnapshot snapshot = delegate.fetchCurrent(city, latitude, longitude);
        cache.put(key, new CacheEntry(snapshot, now));
        return snapshot;
    }

    public void clearCache() {
        cache.clear();
    }

    public int cacheSize() {
        return cache.size();
    }

    private static String cacheKey(String city, double lat, double lon) {
        return city.toLowerCase() + "|" + lat + "|" + lon;
    }

    private record CacheEntry(WeatherSnapshot snapshot, Instant storedAt) {
    }
}
