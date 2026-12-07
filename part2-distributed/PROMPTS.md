# PROMPTS — Part 2 Distributed Weather Alert Hub

Record of prompts / instructions used to produce this module.

## Primary implementation prompt

> Implement Part 2 of a CS design-patterns final as a **different** application from a study-room booking monolith: a **distributed** Weather Alert Notification Hub with 7+ design patterns, a call to an open public API (Open-Meteo), a REST API we create, and RabbitMQ. Include demo-mode in-memory messaging so tests pass without Docker. Package layout: gateway, api, domain, messaging, notify, config, patterns. Spring Boot 3.3.x, Java 21. Required patterns: Singleton, Factory Method, Builder, Strategy, Observer, Adapter, Facade, Template Method, Proxy. REST: POST/GET subscriptions, POST alerts/check/{city}, GET health. Docs: README, PATTERNS, CONTEXT, REFACTORING, PROMPTS. Run `mvn test`, capture outputs.

## Follow-on / refinement prompts (examples)

1. **Demo-mode messaging:** “When `app.demo-mode=true`, use an in-memory broker implementing the same Publisher/Consumer interfaces so unit/acceptance tests pass without RabbitMQ.”
2. **Live API with fallback:** “Provide a driver that can call the real Open-Meteo API with try/catch fallback sample data.”
3. **No Part 1 conflict:** “Do not conflict with part1 studyhub packages; use `org.cs5800.weatheralert`.”
4. **Documentation:** “Write CONTEXT with ASCII UML and communication flow; REFACTORING showing fat-controller before vs facade+messaging after.”

## How to regenerate / extend

```text
Add another Strategy channel (e.g. SlackChannel) and wire it into
NotificationChannelRegistry; cover it in StrategyChannelTest.
Keep demo-mode as the default for CI.
```
