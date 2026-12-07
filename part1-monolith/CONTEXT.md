# Project Context — Campus Study Room Booking Hub (Part 1)

## Context

CS5800 final project, Part 1: a **monolithic** Java 21 Maven console application. Students and faculty book campus study rooms with optional add-ons, role/peak pricing, waitlist notifications, and undoable booking commands. Domain state is in-memory; no Spring.

## Requirements (summary)

- At least seven named design patterns (this module implements nine)
- Plain packages under `studyhub`, `StudyHubDriver` main, JUnit 5
- Facade as the only entry used by Driver and acceptance tests
- Artifacts under `output/` after test + demo runs

## Use cases

1. **Book a room with add-ons** — Student builds a `BookingRequest`, selects projector/whiteboard/catering; facade prices via Strategy, creates booking, confirms it.
2. **Complete a session** — Confirmed booking → check-in → complete; room becomes available and waitlist observers are notified.
3. **Cancel and undo** — User cancels a booking (room freed, waitlist notified); `undo()` restores Confirmed and re-occupies the room.
4. **Waitlist notification** — User joins waitlist for a busy room; when a booking is cancelled/completed, `WaitlistService` prints a notification.

## Architecture

Single deployable JAR. `StudyHubFacade` owns repositories, `RoomFactory`, `CommandInvoker`, `BookingSubject` + observers, and pricing selection. Driver and tests never touch repositories directly. Booking lifecycle is owned by State objects on `Booking`.

## ASCII UML — Class sketch

```
                    <<Facade>>
                  StudyHubFacade
                   /    |    \
                  /     |     \
         RoomFactory  CommandInvoker  BookingSubject
              |             |              |
         Quiet/Group/   BookRoomCmd    WaitlistService
         Multimedia     CancelCmd      ConsoleNotifier
              |
            Room

  BookingRequest.Builder --> BookingRequest
  PricingContext --> PricingStrategy (Student|Faculty|Peak)
  RoomService <--<<decorate>>-- Projector|Whiteboard|Catering
  Booking --> BookingState (Idle|Pending|Confirmed|CheckedIn|Completed|Cancelled)
```

## ASCII UML — Sequence (book → confirm → check-in → complete)

```
Driver          Facade           CommandInvoker    Booking         Subject
  |                |                   |              |               |
  |--book(req)--->|                   |              |               |
  |                |--execute(Book)--->|              |               |
  |                |                   |--new+submit->|               |
  |                |                   |--notify BOOKED-------------->|
  |                |--confirm()----------------------->|               |
  |<-Booking-------|                   |              |               |
  |--checkIn(id)-->|------------------------------->checkIn           |
  |--complete(id)->|------------------------------->complete          |
  |                |--notify ROOM_FREED------------------------------>|
```
