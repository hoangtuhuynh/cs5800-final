# Part 1 — Campus Study Room Booking Hub (Monolith)

Single-deployable Java 21 console app demonstrating nine design patterns with an in-memory domain.

## Requirements

- JDK 21+
- Maven 3.9+

## Build & test

```bash
cd part1-monolith
mvn -q test
```

## Run demo driver

```bash
mvn -q exec:java -Dexec.mainClass=studyhub.StudyHubDriver
```

## Layout

- `src/main/java/studyhub/` — domain, patterns, facade, driver
- `src/test/java/studyhub/` — unit + acceptance tests
- `output/` — test summary, driver stdout, source printout

## Docs

- `PATTERNS.md` — pattern → file map
- `CONTEXT.md` — requirements, use cases, UML sketches
- `REFACTORING.md` — before/after toward the Facade
- `PROMPTS.md` — example AI prompts used
