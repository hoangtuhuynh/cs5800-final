package studyhub;

import org.junit.jupiter.api.Test;
import studyhub.observer.BookingSubject;
import studyhub.observer.ConsoleNotifier;
import studyhub.observer.WaitlistService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObserverTest {

    @Test
    void waitlistNotifiedWhenRoomFreed() {
        BookingSubject subject = new BookingSubject();
        WaitlistService waitlist = new WaitlistService();
        subject.attach(waitlist);
        subject.attach(new ConsoleNotifier());

        waitlist.join("G1", "stu-dana");
        subject.notifyObservers("ROOM_FREED", "G1", "cancelled");

        assertEquals(1, waitlist.getNotifications().size());
        assertTrue(waitlist.getNotifications().get(0).contains("stu-dana"));
        assertTrue(waitlist.getNotifications().get(0).contains("G1"));
    }

    @Test
    void nonFreeEventsDoNotDrainWaitlist() {
        BookingSubject subject = new BookingSubject();
        WaitlistService waitlist = new WaitlistService();
        subject.attach(waitlist);
        waitlist.join("G1", "stu-dana");
        subject.notifyObservers("BOOKED", "G1", "taken");
        assertTrue(waitlist.hasWaiters("G1"));
        assertEquals(0, waitlist.getNotifications().size());
    }
}
