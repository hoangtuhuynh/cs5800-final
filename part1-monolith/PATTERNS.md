# Design Patterns Used (Part 1 Monolith)

| # | Pattern | Key files | Justification |
|---|---------|-----------|---------------|
| 1 | **Singleton** | `config/StudyHubConfig.java` | One shared campus config (name, currency, capacity defaults, base rate) for the whole JVM. |
| 2 | **Factory Method** | `factory/RoomFactory.java`, `model/{Quiet,Group,Multimedia}Room.java` | Creates the correct `Room` subclass from a `RoomType` without callers knowing constructors. |
| 3 | **Builder** | `model/BookingRequest.java` (`BookingRequest.Builder`) | Assembles multi-field booking requests with validation in a readable fluent API. |
| 4 | **Strategy** | `pricing/PricingStrategy.java`, `StudentPricing`, `FacultyPricing`, `PeakHourPricing`, `PricingContext` | Swaps pricing algorithms (role discounts / peak surcharge) without changing booking flow. |
| 5 | **Observer** | `observer/BookingSubject.java`, `WaitlistService`, `ConsoleNotifier` | Decouples booking events (e.g. `ROOM_FREED`) from waitlist and email-style console notifiers. |
| 6 | **Decorator** | `decorator/RoomService.java`, `BasicRoomService`, `ProjectorAddon`, `WhiteboardAddon`, `CateringAddon` | Stacks optional add-ons and costs onto a basic room service at booking time. |
| 7 | **Command** | `command/Command.java`, `BookRoomCommand`, `CancelBookingCommand`, `CommandInvoker` | Encapsulates book/cancel as undoable actions with a centralized undo stack. |
| 8 | **Facade** | `StudyHubFacade.java` | Single entry for Driver and acceptance tests — hides repos, commands, pricing, observers. |
| 9 | **State** | `state/BookingState.java`, `Idle/Pending/Confirmed/CheckedIn/Completed/CancelledState`, `model/Booking.java` | Encodes legal booking lifecycle transitions; illegal ones throw clearly. |
