# Design Patterns — Weather Alert Notification Hub

At least seven patterns are required; this module implements **nine**.

## 1. Singleton — `AppSettings`

Spring `@Component` singleton holding default temperature thresholds, cache TTL, RabbitMQ topology names, and `demoMode`. Injected wherever defaults or messaging mode are needed.

**Where:** `config/AppSettings.java`

## 2. Factory Method — `AlertFactory`

`AlertFactory.create(severity, city, temp, userId, channel)` and `createForThreshold(...)` encapsulate message text and severity selection when building `WeatherAlert` instances.

**Where:** `domain/AlertFactory.java`

## 3. Builder — `WeatherAlert.Builder` / `Subscription.Builder`

Fluent builders for immutable domain objects with required-field validation.

**Where:** `domain/WeatherAlert.java`, `domain/Subscription.java`

## 4. Strategy — `NotificationChannel`

`EmailChannel`, `SmsChannel`, and `PushChannel` implement `NotificationChannel`. `NotificationChannelRegistry` selects the strategy by name; delivery is console-logged for the homework demo.

**Where:** `notify/*Channel.java`, `notify/NotificationChannelRegistry.java`

## 5. Observer — `TemperatureThresholdObserver`

`TemperatureThresholdSubject.evaluateAndNotify(...)` notifies attached observers when a temperature reading is evaluated. The concrete observer records and logs threshold crossings.

**Where:** `patterns/TemperatureThresholdSubject.java`, `patterns/TemperatureThresholdObserver.java`

## 6. Adapter — `OpenMeteoWeatherAdapter`

Adapts the Open-Meteo HTTP JSON API (`java.net.http.HttpClient`) to the `WeatherProvider` port. `parseResponse` is testable without network I/O.

**Where:** `gateway/OpenMeteoWeatherAdapter.java`, `gateway/WeatherProvider.java`

## 7. Facade — `AlertOrchestratorFacade`

Single entry point coordinating: fetch weather → evaluate thresholds (Observer) → Factory Method create alert → publish to broker.

**Where:** `patterns/AlertOrchestratorFacade.java`

## 8. Template Method — `AbstractNotificationSender`

Fixed pipeline `deliver()` = `validate` → `format` → `send`. `ChannelNotificationSender` supplies format/send using the Strategy registry.

**Where:** `notify/AbstractNotificationSender.java`, `notify/ChannelNotificationSender.java`

## 9. Proxy — `CachingWeatherProviderProxy`

Wraps `OpenMeteoWeatherAdapter` (or any `WeatherProvider`) with a TTL cache to reduce public API calls.

**Where:** `gateway/CachingWeatherProviderProxy.java`

## Messaging patterns (supporting)

- **Publisher / Consumer interfaces** with RabbitMQ and in-memory implementations selected by `app.demo-mode`.
