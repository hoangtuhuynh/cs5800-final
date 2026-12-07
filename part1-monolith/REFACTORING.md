# Refactoring Notes — Toward the Facade

## Before

Early sketches had `StudyHubDriver` talking directly to `InMemoryRoomRepository`, `InMemoryBookingRepository`, `BookRoomCommand` / `CancelBookingCommand`, and pricing classes. That scattered orchestration:

- Undo history lived in the Driver (easy to forget after cancel).
- Pricing and add-on composition were duplicated wherever a booking was created.
- Acceptance tests had to wire repositories + observers themselves.
- A small change (e.g. notify waitlist on complete) meant editing every call site.

## After

Everything goes through `StudyHubFacade`:

- `registerRoom`, `book`, `cancel`, `undo`, `checkIn`, `complete`, `listBookings`
- `CommandInvoker` undo stack is centralized inside the facade
- Pricing is selected via `PricingStrategy` / `PricingContext` (role or peak)
- Decorators compose add-ons inside `book(...)`
- Observers (`WaitlistService`, `ConsoleNotifier`) attach once in the facade constructor

## Benefit

- **Single entry** for Driver and tests — simpler API surface
- **Easier tests** — acceptance flows exercise one object
- **Open/closed** — new pricing strategies or add-on decorators plug in without changing callers
- **Consistent undo** — every book/cancel goes through the same invoker
