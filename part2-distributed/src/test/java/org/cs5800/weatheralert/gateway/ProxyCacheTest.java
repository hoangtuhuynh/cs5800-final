package org.cs5800.weatheralert.gateway;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProxyCacheTest {

    @Test
    void cachesWithinTtlAndHitsDelegateOnce() {
        AtomicInteger calls = new AtomicInteger();
        WeatherProvider delegate = (city, lat, lon) -> {
            calls.incrementAndGet();
            return new WeatherSnapshot(city, lat, lon, 18.0, Instant.now(), "mock");
        };

        CachingWeatherProviderProxy proxy = new CachingWeatherProviderProxy(delegate, 60_000);

        WeatherSnapshot first = proxy.fetchCurrent("Boston", 42.0, -71.0);
        WeatherSnapshot second = proxy.fetchCurrent("Boston", 42.0, -71.0);

        assertEquals(18.0, first.temperatureC());
        assertEquals(18.0, second.temperatureC());
        assertEquals(1, calls.get());
        assertEquals(1, proxy.cacheSize());
    }

    @Test
    void expiresAfterTtl() throws InterruptedException {
        AtomicInteger calls = new AtomicInteger();
        WeatherProvider delegate = (city, lat, lon) -> {
            calls.incrementAndGet();
            return new WeatherSnapshot(city, lat, lon, 10.0 + calls.get(), Instant.now(), "mock");
        };

        CachingWeatherProviderProxy proxy = new CachingWeatherProviderProxy(delegate, 20);
        proxy.fetchCurrent("A", 1, 1);
        Thread.sleep(40);
        WeatherSnapshot after = proxy.fetchCurrent("A", 1, 1);

        assertEquals(2, calls.get());
        assertEquals(12.0, after.temperatureC());
    }
}
