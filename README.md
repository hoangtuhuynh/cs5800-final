# CS Final — Monolith and Distributed Applications

Two independent Java applications that satisfy the final project requirements: a **monolith** (Part 1) and a **distributed** system (Part 2), each with **9 design patterns**, unit + acceptance tests, refactoring notes, UML/context docs, and demo drivers.

| Part | App | Module | Tests |
|------|-----|--------|-------|
| 1 | Campus Study Room Booking Hub (monolith) | [`part1-monolith/`](part1-monolith/) | 21 passing |
| 2 | Weather Alert Notification Hub (distributed) | [`part2-distributed/`](part2-distributed/) | 19 passing |

Part 2 is intentionally unrelated to Part 1.

## Quick start

### Part 1 — Monolith

```bash
cd part1-monolith
mvn -q test
mvn -q exec:java -Dexec.mainClass=studyhub.StudyHubDriver
```

### Part 2 — Distributed

```bash
cd part2-distributed
mvn -q test                                          # demo-mode (no Docker)
mvn -q spring-boot:run                               # REST on :8081
mvn -q exec:java -Dexec.mainClass=org.cs5800.weatheralert.WeatherAlertDriver
```

Real RabbitMQ:

```bash
cd part2-distributed
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.arguments=--app.demo-mode=false
```

## Docs map

| Doc | Part 1 | Part 2 |
|-----|--------|--------|
| Context / use cases / UML | `part1-monolith/CONTEXT.md` | `part2-distributed/CONTEXT.md` |
| Patterns | `part1-monolith/PATTERNS.md` | `part2-distributed/PATTERNS.md` |
| Refactoring | `part1-monolith/REFACTORING.md` | `part2-distributed/REFACTORING.md` |
| AI prompts | `part1-monolith/PROMPTS.md` | `part2-distributed/PROMPTS.md` |
| Demo output | `part1-monolith/output/` | `part2-distributed/output/` |

## Design patterns overview

**Part 1:** Singleton, Factory Method, Builder, Strategy, Observer, Decorator, Command, Facade, State

**Part 2:** Singleton, Factory Method, Builder, Strategy, Observer, Adapter, Facade, Template Method, Proxy

## Video

You still need to record the required walkthrough. Use [`VIDEO_SCRIPT.md`](VIDEO_SCRIPT.md) as a talking outline while you run the drivers and curl the REST API.
