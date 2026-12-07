# Example AI Prompts Used

Prompts sketched while generating and refactoring Part 1:

1. **Scaffold**  
   “Create a Java 21 Maven module `part1-monolith` for a campus study-room booking hub using Singleton, Factory Method, Builder, Strategy, Observer, Decorator, Command, Facade, and State. Include `StudyHubFacade` and `StudyHubDriver`.”

2. **Pricing Strategy**  
   “Extract Student, Faculty, and PeakHour pricing into a `PricingStrategy` interface with a `PricingContext`. Faculty gets 30% off, students 15%, peak hours 1.4×.”

3. **Facade refactor**  
   “Refactor so Driver and acceptance tests only call `StudyHubFacade`. Move Command undo stack and observer wiring into the facade.”

4. **State machine**  
   “Implement booking lifecycle Idle → Pending → Confirmed → CheckedIn → Completed, plus Cancelled, with illegal transitions throwing `IllegalStateException`.”

5. **Acceptance tests**  
   “Write JUnit 5 acceptance tests for full book→confirm→checkIn→complete, cancel with undo, and waitlist notification when a room is freed.”

6. **Artifacts**  
   “After `mvn test` and running `StudyHubDriver`, write surefire summary and driver stdout under `output/`, plus a concatenated source printout.”
