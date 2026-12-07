package org.cs5800.weatheralert.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;

/**
 * Adapter pattern: adapts the Open-Meteo HTTP JSON API to WeatherProvider.
 */
@Component
public class OpenMeteoWeatherAdapter implements WeatherProvider {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    @Autowired
    public OpenMeteoWeatherAdapter(
            ObjectMapper objectMapper,
            @Value("${app.weather.open-meteo-base-url:https://api.open-meteo.com/v1/forecast}") String baseUrl) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
    }

    /** Package-visible for tests that inject a custom client. */
    OpenMeteoWeatherAdapter(HttpClient httpClient, ObjectMapper objectMapper, String baseUrl) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
    }

    @Override
    public WeatherSnapshot fetchCurrent(String city, double latitude, double longitude) {
        String url = baseUrl
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("Open-Meteo HTTP " + response.statusCode());
            }
            return parseResponse(city, latitude, longitude, response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Open-Meteo request interrupted", e);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to fetch weather from Open-Meteo: " + e.getMessage(), e);
        }
    }

    /**
     * Parses Open-Meteo JSON. Exposed for AdapterParsingTest without network.
     */
    public WeatherSnapshot parseResponse(String city, double latitude, double longitude, String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode current = root.path("current");
            if (current.isMissingNode()) {
                throw new IllegalArgumentException("Missing 'current' node in Open-Meteo response");
            }
            double temp = current.path("temperature_2m").asDouble();
            String time = current.path("time").asText(null);
            Instant observedAt = time != null ? normalizeOpenMeteoTime(time) : Instant.now();
            return new WeatherSnapshot(city, latitude, longitude, temp, observedAt, "open-meteo");
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to parse Open-Meteo JSON: " + e.getMessage(), e);
        }
    }

    static Instant normalizeOpenMeteoTime(String time) {
        // Open-Meteo returns e.g. "2024-06-01T12:00" without zone — treat as UTC.
        if (time.endsWith("Z")) {
            return Instant.parse(time);
        }
        if (time.length() == 16) {
            return Instant.parse(time + ":00Z");
        }
        return Instant.parse(time + "Z");
    }
}
