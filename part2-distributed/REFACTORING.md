# REFACTORING — From fat controller to distributed patterns

## Before (anti-pattern sketch)

A single “god” controller did everything inline:

```java
@PostMapping("/alerts/check/{city}")
public String check(@PathVariable String city) {
    // 1. HTTP call to Open-Meteo buried in controller
    String json = httpClient.send(...).body();
    double temp = parseSomehow(json);

    // 2. Hard-coded threshold logic
    if (temp < 0 || temp > 35) {
        // 3. Direct console / email send — no messaging
        System.out.println("ALERT " + city + " " + temp);
        sendEmailSomehow(city, temp);
    }
    return "ok";
}
```

Problems:

- Controllers know HTTP APIs, thresholds, delivery channels, and transport.
- No test seam for weather (network required).
- No broker — cannot scale consumers independently.
- Channel choice and formatting duplicated / untestable.
- Threshold crossings invisible to other components (no Observer).

## After (current design)

Responsibilities split across packages and patterns:

| Concern | After |
|---------|--------|
| HTTP API surface | Thin `AlertController` / `SubscriptionController` |
| Orchestration | `AlertOrchestratorFacade` (Facade) |
| Weather I/O | `OpenMeteoWeatherAdapter` (Adapter) behind `WeatherProvider` |
| Caching | `CachingWeatherProviderProxy` (Proxy) |
| Threshold events | `TemperatureThresholdSubject` + Observer |
| Alert construction | `AlertFactory` + Builders |
| Async boundary | `AlertPublisher` / `AlertConsumer` (Rabbit or in-memory) |
| Delivery | Template Method sender + Strategy channels |
| Defaults | Singleton `AppSettings` |

```
Controller → Facade → [Proxy→Adapter | Observer | Factory | Publisher]
                                              ↓
                                         Consumer → Template → Strategy
```

## Refactoring steps taken

1. Extract `WeatherProvider` port; implement Open-Meteo Adapter with pure `parseResponse` for unit tests.
2. Wrap provider with Caching Proxy (TTL).
3. Move threshold evaluation to Observer subject; stop embedding `if (temp …)` in controllers.
4. Introduce Factory Method + Builders for alerts/subscriptions.
5. Replace direct `sendEmail` with Strategy channels and Template Method pipeline.
6. Insert messaging boundary (RabbitMQ) with demo-mode in-memory implementation sharing the same interfaces.
7. Collapse controller orchestration into Facade so REST and `WeatherAlertDriver` share one path.

## Result

- Controllers stay HTTP-only.
- Unit tests mock `WeatherProvider` — no network.
- Acceptance test proves subscribe → check → channel delivery in demo-mode without Docker.
- Switching to real RabbitMQ is a config flip (`app.demo-mode=false`) plus `docker compose up`.
