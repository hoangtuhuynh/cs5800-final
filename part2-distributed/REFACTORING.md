# REFACTORING — From fat controller to distributed layers

## Before (anti-pattern / initial draft)

A single controller (or fat facade) mixed HTTP, weather I/O, thresholds, and delivery:

```java
@PostMapping("/alerts/check/{city}")
public String check(@PathVariable String city) {
    String json = httpClient.send(...).body();
    double temp = parseSomehow(json);
    if (temp < 0 || temp > 35) {
        System.out.println("ALERT " + city + " " + temp);
        sendEmailSomehow(city, temp);
    }
    return "ok";
}
```

In the first GitHub draft, `SubscriptionController` still built domain objects itself,
and `AlertOrchestratorFacade` both fetched weather and looped evaluate/publish inline.

Problems:

- Controllers knew domain construction details
- Facade mixed “get weather” with “decide + publish”
- Harder to test evaluate/publish without constructing the full orchestrator

## After (this refactor pass)

| Concern | After |
|---------|--------|
| HTTP API surface | Thin `AlertController` / `SubscriptionController` |
| Subscription create/list | `SubscriptionService` |
| Orchestration (fetch then evaluate) | `AlertOrchestratorFacade` |
| Evaluate thresholds + publish | `AlertEvaluationService` |
| Weather I/O | `OpenMeteoWeatherAdapter` (Adapter) + `CachingWeatherProviderProxy` |
| Threshold events | Observer subject/observer |
| Async boundary | `AlertPublisher` / `AlertConsumer` (Rabbit or in-memory) |
| Delivery | Template Method sender + Strategy channels |

```
Controller → SubscriptionService / Facade
Facade → WeatherProvider (Proxy→Adapter)
       → AlertEvaluationService → Observer + Publisher → Consumer → Strategy
```

## Refactoring steps taken

1. Extract `WeatherProvider` port; Open-Meteo Adapter with pure `parseResponse`.
2. Wrap provider with Caching Proxy.
3. Move threshold evaluation to Observer subject.
4. Introduce Factory Method + Builders for alerts/subscriptions.
5. Replace direct send with Strategy channels + Template Method pipeline.
6. Insert messaging boundary (RabbitMQ / demo-mode in-memory).
7. **Second pass:** extract `SubscriptionService` and `AlertEvaluationService` so controllers and facade stay thin.

## Result

- Controllers stay HTTP-only.
- Facade coordinates; evaluation/publish is independently testable.
- Unit/acceptance tests pass in demo-mode without Docker.
- Real RabbitMQ remains a config flip (`app.demo-mode=false`) plus `docker compose up`.
