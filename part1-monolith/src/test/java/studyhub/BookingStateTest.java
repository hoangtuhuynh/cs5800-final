package studyhub;

import org.junit.jupiter.api.Test;
import studyhub.model.Booking;
import studyhub.model.UserRole;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingStateTest {

    private Booking newBooking() {
        return new Booking("u1", "R1",
                LocalDateTime.of(2026, 5, 1, 10, 0),
                LocalDateTime.of(2026, 5, 1, 12, 0),
                UserRole.STUDENT, "basic", 20.0);
    }

    @Test
    void happyPathIdleToCompleted() {
        Booking b = newBooking();
        assertEquals("Idle", b.getStateName());
        b.submit();
        assertEquals("Pending", b.getStateName());
        b.confirm();
        assertEquals("Confirmed", b.getStateName());
        b.checkIn();
        assertEquals("CheckedIn", b.getStateName());
        b.complete();
        assertEquals("Completed", b.getStateName());
    }

    @Test
    void cancelFromConfirmed() {
        Booking b = newBooking();
        b.submit();
        b.confirm();
        b.cancel();
        assertEquals("Cancelled", b.getStateName());
    }

    @Test
    void illegalTransitionsThrow() {
        Booking b = newBooking();
        assertThrows(IllegalStateException.class, b::confirm);
        b.submit();
        assertThrows(IllegalStateException.class, b::checkIn);
        b.confirm();
        b.checkIn();
        assertThrows(IllegalStateException.class, b::cancel);
        b.complete();
        assertThrows(IllegalStateException.class, b::cancel);
    }
}
