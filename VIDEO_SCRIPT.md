# Video script outline (≤20 minutes total)

Record **one** video with two clearly labeled segments. Screen-share the IDE + terminal. Speak in your own words — this outline is a checklist, not a script to read verbatim.

---

## Segment 1 — Part 1 Monolith (under 10 minutes)

**Title card / say:** “Part 1 — Campus Study Room Booking Hub, monolith.”

1. **Context (≈1 min)**  
   Open `part1-monolith/CONTEXT.md`. Explain: students/faculty book study rooms with pricing, add-ons, waitlist, undo. Single deployable JVM process, in-memory repos.

2. **Architecture + UML (≈1 min)**  
   Show ASCII UML in CONTEXT.md. Point at `StudyHubFacade` as the single entry; Driver and tests never talk to repos directly after refactor.

3. **Design patterns (≈3 min)** — open `PATTERNS.md`, then jump into code:  
   - Singleton → `StudyHubConfig`  
   - Factory → `RoomFactory`  
   - Builder → `BookingRequest.Builder`  
   - Strategy → `StudentPricing` / `FacultyPricing` / `PeakHourPricing`  
   - Decorator → projector / whiteboard / catering  
   - Observer → waitlist when a room frees  
   - Command + undo → `CommandInvoker`  
   - State → booking lifecycle  
   - Facade → `StudyHubFacade`

4. **Run the system (≈2 min)**  
   ```bash
   cd part1-monolith
   mvn -q test
   mvn -q exec:java -Dexec.mainClass=studyhub.StudyHubDriver
   ```  
   Narrate driver sections: book, pricing, decorators, waitlist, undo.

5. **Refactoring (≈1–2 min)**  
   Open `REFACTORING.md`. Before: Driver coupled to commands/repos. After: Facade + Strategy + Command stack. Benefit: testable, open/closed for new pricing/add-ons.

6. **Request → response walkthrough (≈1 min)**  
   Trace: Driver → Facade.book → BookRoomCommand → State transitions → pricing → observers.

---

## Segment 2 — Part 2 Distributed (under 10 minutes)

**Title card / say:** “Part 2 — Weather Alert Notification Hub, distributed. Unrelated to Part 1.”

1. **Context + why distributed (≈1 min)**  
   Open `part2-distributed/CONTEXT.md`. Boundaries: gateway (Open-Meteo), REST API, messaging (RabbitMQ), notification worker.

2. **Required integrations (≈2 min)**  
   - **Public API:** `OpenMeteoWeatherAdapter` + caching Proxy  
   - **Your REST API:** show controllers; curl health / subscribe / check  
   - **RabbitMQ:** `docker-compose.yml`, exchange/queue; mention demo-mode in-memory broker for tests

3. **Patterns (≈2–3 min)**  
   Factory, Builder, Strategy channels, Observer thresholds, Adapter, Proxy cache, Template Method sender, Facade orchestrator, Singleton settings.

4. **Run demos (≈2–3 min)**  
   ```bash
   cd part2-distributed
   mvn -q test
   mvn -q exec:java -Dexec.mainClass=org.cs5800.weatheralert.WeatherAlertDriver
   mvn -q spring-boot:run
   # then curl examples from README
   ```  
   Optional: `docker compose up -d` and `--app.demo-mode=false` to show real broker.

5. **Refactoring + message flow (≈1–2 min)**  
   Open `REFACTORING.md`. Flow: REST check → Facade fetch → Observer evaluate → Publisher → Consumer → Strategy channel.

---

## Tips

- Label segments on screen (“PART 1”, “PART 2”).  
- Keep total ≤ 20 minutes.  
- Show tests passing — graders look for unit + acceptance tests.  
- You are responsible for understanding the code; pause on Facade / Command / messaging and explain *why*.
