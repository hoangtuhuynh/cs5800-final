# CONTEXT — Weather Alert Notification Hub

## Context

Part 2 of a CS design-patterns final: a **distributed** weather-alert notification hub, deliberately unrelated to Part 1’s study-room booking monolith. Components communicate through a REST API you own, a public weather API (Open-Meteo), and a message broker (RabbitMQ), with a demo-mode in-memory bus for offline tests.

## Requirements

1. **Public API:** Open-Meteo forecast current temperature (`temperature_2m`), no API key.
2. **REST API you create:** subscriptions CRUD-lite + alert check + health.
3. **Message broker:** RabbitMQ exchange `weather.alerts`, queue `weather.notifications`; demo-mode uses `InMemoryMessageBroker`.
4. **7+ design patterns** with clear package boundaries.
5. **Tests** pass without Docker/RabbitMQ when `app.demo-mode=true`.

## Use cases

| # | Use case | Flow |
|---|----------|------|
| UC1 | Subscribe to city alerts | Client `POST /api/subscriptions` → store Subscription (Builder + defaults from Singleton AppSettings) |
| UC2 | List subscriptions | `GET /api/subscriptions` |
| UC3 | Check city weather | `POST /api/alerts/check/{city}` → Facade: Proxy/Adapter fetch → Observer evaluate → Factory alert → publish |
| UC4 | Deliver notification | Consumer receives alert → Template Method sender → Strategy channel (EMAIL/SMS/PUSH) |
| UC5 | Health / ops | `GET /api/health` reports demoMode and messaging backend |
| UC6 | Scripted demo | `WeatherAlertDriver` runs UC3/UC4 without HTTP; live API with fallback |

## Architecture

```
┌─────────────┐     REST      ┌──────────────────┐
│   Client    │──────────────▶│  api/ Controllers │
└─────────────┘               └────────┬─────────┘
                                       │
                                       ▼
                              ┌────────────────────┐
                              │ AlertOrchestrator  │  Facade
                              │      Facade        │
                              └────────┬───────────┘
                 ┌─────────────────────┼─────────────────────┐
                 ▼                     ▼                     ▼
        ┌────────────────┐   ┌──────────────────┐   ┌─────────────────┐
        │ Caching Proxy  │   │ Threshold Subject│   │ AlertPublisher  │
        │  → Adapter     │   │  → Observer      │   │ (Rabbit/Memory) │
        │  → Open-Meteo  │   └──────────────────┘   └────────┬────────┘
        └────────────────┘                                   │
                                                             ▼
                                                    ┌─────────────────┐
                                                    │ AlertConsumer   │
                                                    │ → Template+     │
                                                    │   Strategy      │
                                                    └─────────────────┘
```

### Package map

| Package | Responsibility |
|---------|----------------|
| `gateway` | WeatherProvider, OpenMeteo Adapter, Caching Proxy |
| `api` | Spring REST controllers + DTOs |
| `domain` | Subscription, WeatherAlert, Threshold, Factory, Repository |
| `messaging` | Publisher/Consumer, Rabbit + InMemory |
| `notify` | Strategy channels + Template Method |
| `config` | AppSettings (Singleton), messaging/weather beans |
| `patterns` | Observer subject/observer, Facade |

## ASCII UML (core types)

```
«interface» WeatherProvider
        ^
        |<<adapts>>
OpenMeteoWeatherAdapter <--- CachingWeatherProviderProxy

AlertOrchestratorFacade
  - weatherProvider: WeatherProvider
  - subscriptionRepository
  - thresholdSubject
  - alertPublisher
  + checkCity(city): List<WeatherAlert>

«interface» AlertPublisher          «interface» AlertConsumer
  + publish(alert)                    + onAlert(alert)
        ^                                   ^
        |                                   |
InMemoryMessageBroker / RabbitAlertPublisher
NotificationAlertConsumer ──▶ ChannelNotificationSender
                                    | extends AbstractNotificationSender
                                    | uses NotificationChannel (Strategy)
                                    ├── EmailChannel
                                    ├── SmsChannel
                                    └── PushChannel

Subscription ──▶ Threshold
AlertFactory ──▶ WeatherAlert (Builder)
AppSettings «singleton bean»
```

## Communication flow (alert check)

```
Client
  │ POST /api/alerts/check/Boston
  ▼
AlertController
  │
  ▼
AlertOrchestratorFacade.checkCity("Boston")
  │ 1. Load subscriptions for Boston
  │ 2. CachingWeatherProviderProxy.fetchCurrent(...)
  │      └─ (miss) OpenMeteoWeatherAdapter → HTTPS Open-Meteo
  │ 3. TemperatureThresholdSubject.evaluateAndNotify(...)
  │      └─ TemperatureThresholdObserver (if crossed)
  │ 4. AlertFactory.createForThreshold(...)
  │ 5. AlertPublisher.publish(alert)
  │      ├─ demo-mode: InMemoryMessageBroker → subscribers
  │      └─ rabbit: exchange weather.alerts → queue weather.notifications
  ▼
NotificationAlertConsumer.onAlert
  │ AbstractNotificationSender.deliver (validate/format/send)
  ▼
EmailChannel | SmsChannel | PushChannel  (console log)
```

## Demo-mode vs production messaging

- **`app.demo-mode=true` (default):** Rabbit auto-config excluded; `InMemoryMessageBroker` is the `AlertPublisher`; consumers subscribed in-process. Tests need no Docker.
- **`app.demo-mode=false`:** `docker compose up` RabbitMQ; `RabbitAlertPublisher` + `@RabbitListener` on `weather.notifications`.
