package studyhub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import studyhub.model.Booking;
import studyhub.model.BookingRequest;
import studyhub.model.RoomType;
import studyhub.model.UserRole;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudyHubAcceptanceTest {

    private StudyHubFacade hub;

    @BeforeEach
    void setUp() {
        hub = new StudyHubFacade();
        hub.registerRoom(RoomType.GROUP, "G1", "Collab Pod");
        hub.registerRoom(RoomType.QUIET, "Q1", "Silent Stack");
    }

    @Test
    void fullLifecycleBookPayConfirmCheckInComplete() {
        BookingRequest req = new BookingRequest.Builder()
                .userId("stu-alice")
                .roomId("G1")
                .start(LocalDateTime.of(2026, 5, 1, 10, 0))
                .end(LocalDateTime.of(2026, 5, 1, 12, 0))
                .role(UserRole.STUDENT)
                .build();

        Booking booking = hub.book(req, true, false, false);
        assertEquals("Confirmed", booking.getStateName());
        assertTrue(booking.getPrice() > 0);
        assertTrue(booking.getServiceDescription().contains("Projector"));
        assertFalse(hub.findRoom("G1").orElseThrow().isAvailable());

        hub.checkIn(booking.getId());
        assertEquals("CheckedIn", hub.findBooking(booking.getId()).orElseThrow().getStateName());

        hub.complete(booking.getId());
        assertEquals("Completed", hub.findBooking(booking.getId()).orElseThrow().getStateName());
        assertTrue(hub.findRoom("G1").orElseThrow().isAvailable());
    }

    @Test
    void cancelWithUndoRestoresBooking() {
        BookingRequest req = new BookingRequest.Builder()
                .userId("fac-bob")
                .roomId("Q1")
                .start(LocalDateTime.of(2026, 5, 1, 9, 0))
                .end(LocalDateTime.of(2026, 5, 1, 10, 0))
                .role(UserRole.FACULTY)
                .build();
        Booking booking = hub.book(req, false, false, false);
        String id = booking.getId();

        hub.cancel(id);
        assertEquals("Cancelled", hub.findBooking(id).orElseThrow().getStateName());
        assertTrue(hub.findRoom("Q1").orElseThrow().isAvailable());

        assertTrue(hub.undo());
        assertEquals("Confirmed", hub.findBooking(id).orElseThrow().getStateName());
        assertFalse(hub.findRoom("Q1").orElseThrow().isAvailable());
    }

    @Test
    void waitlistNotifiedWhenRoomFreed() {
        hub.joinWaitlist("G1", "stu-dana");

        BookingRequest req = new BookingRequest.Builder()
                .userId("stu-eve")
                .roomId("G1")
                .start(LocalDateTime.of(2026, 5, 2, 9, 0))
                .end(LocalDateTime.of(2026, 5, 2, 11, 0))
                .role(UserRole.STUDENT)
                .build();
        Booking booking = hub.book(req, false, true, false);
        hub.cancel(booking.getId());

        assertEquals(1, hub.getWaitlist().getNotifications().size());
        assertTrue(hub.getWaitlist().getNotifications().get(0).contains("stu-dana"));
    }
}
