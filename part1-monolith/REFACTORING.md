# Refactoring Notes — Toward the Facade (and beyond)

## Before (initial draft on GitHub — commit `45e3c77`)

`StudyHubFacade` owned too many details in one class:

- Decorator stacking (`ProjectorAddon` / `WhiteboardAddon` / `CateringAddon`) lived inline in `book(...)`
- Book / cancel / check-in / complete / undo were all implemented directly in the facade
- That made the facade harder to read and harder to unit-test in isolation

Earlier sketches were even more coupled: Driver talked to repositories and commands directly, with undo history scattered at call sites.

## After (this refactor pass)

Responsibilities split while keeping one public entry point:

| Concern | Class |
|---------|--------|
| Public API for Driver + acceptance tests | `StudyHubFacade` (thin) |
| Booking lifecycle + command execution | `BookingApplicationService` |
| Decorator stack composition | `RoomAddonComposer` |
| Undo stack | `CommandInvoker` (unchanged) |
| Pricing / observers / state | existing pattern classes |

Flow:

```
Driver / Tests → StudyHubFacade → BookingApplicationService
                                      ├─ RoomAddonComposer (Decorator)
                                      ├─ BookRoomCommand / CancelBookingCommand
                                      └─ Booking state transitions + Observer notify
```

## Benefit

- **Single entry** still exists (Facade) — Driver/tests unchanged
- **Cleaner separation** — facade wires; application service executes
- **Easier to extend** — new add-ons only touch `RoomAddonComposer`
- **Maintainability** — booking lifecycle changes no longer bloat the facade
