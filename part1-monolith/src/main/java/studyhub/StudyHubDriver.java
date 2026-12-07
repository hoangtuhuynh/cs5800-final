package studyhub;

import studyhub.model.Booking;
import studyhub.model.BookingRequest;
import studyhub.model.RoomType;
import studyhub.model.UserRole;

import java.time.LocalDateTime;

/**
 * Console demo — happy path, waitlist, undo, decorators, and pricing strategies.
 */
public class StudyHubDriver {

    public static void main(String[] args) {
        System.out.println("=== Campus Study Room Booking Hub (MONOLITH) ===");
        StudyHubFacade hub = new StudyHubFacade();

        System.out.println();
        System.out.println("=== Register Rooms (Factory Method) ===");
        hub.registerRoom(RoomType.QUIET, "Q1", "Silent Stack");
        hub.registerRoom(RoomType.GROUP, "G1", "Collab Pod");
        hub.registerRoom(RoomType.MULTIMEDIA, "M1", "Media Lab");

        System.out.println();
        System.out.println("=== Book with Decorators + Student Pricing ===");
        LocalDateTime start = LocalDateTime.of(2026, 5, 1, 10, 0);
        LocalDateTime end = start.plusHours(2);
        BookingRequest studentReq = new BookingRequest.Builder()
                .userId("stu-alice")
                .roomId("G1")
                .start(start)
                .end(end)
                .role(UserRole.STUDENT)
                .build();
        Booking b1 = hub.book(studentReq, true, true, false);
        System.out.println("Booked: " + b1);

        System.out.println();
        System.out.println("=== Lifecycle: check-in -> complete ===");
        hub.checkIn(b1.getId());
        hub.complete(b1.getId());
        System.out.println("Final state: " + hub.findBooking(b1.getId()).orElseThrow());

        System.out.println();
        System.out.println("=== Faculty booking + Peak pricing demo ===");
        BookingRequest facultyReq = new BookingRequest.Builder()
                .userId("fac-bob")
                .roomId("M1")
                .start(LocalDateTime.of(2026, 5, 1, 12, 0))
                .end(LocalDateTime.of(2026, 5, 1, 14, 0))
                .role(UserRole.FACULTY)
                .build();
        Booking b2 = hub.book(facultyReq, true, false, true);
        System.out.println("Faculty booked: " + b2);

        BookingRequest peakReq = new BookingRequest.Builder()
                .userId("stu-cara")
                .roomId("Q1")
                .start(LocalDateTime.of(2026, 5, 1, 18, 0))
                .end(LocalDateTime.of(2026, 5, 1, 19, 0))
                .role(UserRole.STUDENT)
                .build();
        Booking b3 = hub.bookWithPeakPricing(peakReq, false, false, false);
        System.out.println("Peak booked: " + b3);

        System.out.println();
        System.out.println("=== Waitlist: user waits for G1, then cancel frees it ===");
        hub.joinWaitlist("G1", "stu-dana");
        // Re-book G1 then cancel to trigger waitlist
        BookingRequest rebook = new BookingRequest.Builder()
                .userId("stu-eve")
                .roomId("G1")
                .start(LocalDateTime.of(2026, 5, 2, 9, 0))
                .end(LocalDateTime.of(2026, 5, 2, 11, 0))
                .role(UserRole.STUDENT)
                .build();
        Booking b4 = hub.book(rebook, false, true, false);
        System.out.println("Holding G1: " + b4);
        hub.cancel(b4.getId());
        System.out.println("Waitlist notifications: " + hub.getWaitlist().getNotifications());

        System.out.println();
        System.out.println("=== Undo last cancel (Command) ===");
        hub.undo();
        System.out.println("After undo, booking " + b4.getId() + " state="
                + hub.findBooking(b4.getId()).map(Booking::getStateName).orElse("gone"));
        System.out.println("Room G1 available="
                + hub.findRoom("G1").map(r -> r.isAvailable()).orElse(false));

        System.out.println();
        System.out.println("=== List all bookings ===");
        hub.listBookings().forEach(b -> System.out.println("  " + b));

        System.out.println();
        System.out.println("=== Demo complete ===");
    }
}
