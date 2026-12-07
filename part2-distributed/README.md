# Part 2 — Weather Alert Notification Hub (Distributed)

Distributed design-patterns project: users subscribe to city weather alerts. A weather ingest component fetches live data from the free **Open-Meteo** API (no API key). Your **REST API** manages subscriptions and triggers checks. Alerts are published to **RabbitMQ** (or an in-memory broker in demo-mode); a notification worker consumes and delivers via channel **Strategy** implementations.

Unrelated to Part 1 study-room booking — packages live under `org.cs5800.weatheralert`.

## Requirements

- Java 21
- Maven 3.9+
- Docker (only when using real RabbitMQ)

## Quick start (demo-mode — no Docker)

```bash
cd part2-distributed
mvn -q test
mvn -q spring-boot:run
```

Default `app.demo-mode=true` uses an in-memory message bus implementing the same `AlertPublisher` / `AlertConsumer` interfaces. Unit and acceptance tests pass **without** RabbitMQ.

## Real RabbitMQ + live Open-Meteo

```bash
# 1) Start broker
docker compose up -d

# Management UI: http://localhost:15672  (guest/guest)
# AMQP: localhost:5672

# 2) Run with demo-mode disabled
mvn spring-boot:run -Dspring-boot.run.arguments=--app.demo-mode=false
```

Exchange `weather.alerts` → queue `weather.notifications` (routing key `alert.created`).

## REST API (port 8081)

```bash
# Health
curl -s http://localhost:8081/api/health | jq

# Subscribe
curl -s -X POST http://localhost:8081/api/subscriptions \
  -H 'Content-Type: application/json' \
  -d '{
    "userId": "u1",
    "city": "Boston",
    "lat": 42.3601,
    "lon": -71.0589,
    "minTempC": 0,
    "maxTempC": 25,
    "channel": "EMAIL"
  }' | jq

# List subscriptions
curl -s http://localhost:8081/api/subscriptions | jq

# Check city (fetches Open-Meteo, evaluates thresholds, publishes alerts)
curl -s -X POST http://localhost:8081/api/alerts/check/Boston | jq
```

Channels: `EMAIL`, `SMS`, `PUSH` (console-logged strategies).

## Scripted driver (no HTTP)

```bash
mvn -q exec:java -Dexec.mainClass=org.cs5800.weatheralert.WeatherAlertDriver
```

Attempts a live Open-Meteo call; on failure falls back to sample temperatures.

## Design patterns (9)

See [PATTERNS.md](PATTERNS.md). Architecture / UML: [CONTEXT.md](CONTEXT.md). Refactoring story: [REFACTORING.md](REFACTORING.md).

## Project layout

```
weatheralert/
  gateway/     — Open-Meteo Adapter + Caching Proxy
  api/         — REST controllers
  domain/      — Subscription, Alert, Threshold, Factory, Builder
  messaging/   — RabbitMQ + InMemory publisher/consumer
  notify/      — Strategy channels + Template Method sender
  config/      — Spring + Rabbit / demo-mode wiring
  patterns/    — Observer, Facade
```

## Configuration

| Property | Default | Meaning |
|----------|---------|---------|
| `app.demo-mode` | `true` | In-memory broker (no RabbitMQ) |
| `spring.rabbitmq.host` | `localhost` | Used when demo-mode=false |
| `app.rabbit.exchange` | `weather.alerts` | Topic exchange |
| `app.rabbit.queue` | `weather.notifications` | Consumer queue |

## Tests

```bash
mvn -q test
```

Outputs for submission are under `output/` (`test-results.txt`, `weatheralert-output.txt`, `source-code-printout.txt`).
