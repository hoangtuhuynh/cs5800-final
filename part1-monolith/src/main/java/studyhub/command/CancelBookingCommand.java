package studyhub.command;

import studyhub.model.Booking;
import studyhub.observer.BookingSubject;
import studyhub.repository.InMemoryBookingRepository;
import studyhub.repository.InMemoryRoomRepository;

/**
 * Command — cancel a booking and free the room (undo re-confirms if possible).
 */
public class CancelBookingCommand implements Command {

    private final InMemoryRoomRepository rooms;
    private final InMemoryBookingRepository bookings;
    private final BookingSubject subject;
    private final String bookingId;
    private Booking cancelled;
    private String priorState;

    public CancelBookingCommand(InMemoryRoomRepository rooms,
                                InMemoryBookingRepository bookings,
                                BookingSubject subject,
                                String bookingId) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.subject = subject;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        cancelled = bookings.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown booking: " + bookingId));
        priorState = cancelled.getStateName();
        cancelled.cancel();
        rooms.findById(cancelled.getRoomId()).ifPresent(room -> room.setAvailable(true));
        subject.notifyObservers("ROOM_FREED", cancelled.getRoomId(),
                "Cancelled booking " + cancelled.getId() + " (was " + priorState + ")");
        System.out.println("[Cancel] Cancelled " + cancelled.getId());
    }

    @Override
    public void undo() {
        if (cancelled == null) {
            return;
        }
        // Restore to Confirmed if it was Pending or Confirmed before cancel
        if ("Pending".equals(priorState) || "Confirmed".equals(priorState)) {
            cancelled.setState(new studyhub.state.ConfirmedState());
            rooms.findById(cancelled.getRoomId()).ifPresent(room -> room.setAvailable(false));
            subject.notifyObservers("BOOKED", cancelled.getRoomId(),
                    "Undo cancel — booking " + cancelled.getId() + " restored to Confirmed");
            System.out.println("[Cancel] Undo restore " + cancelled.getId() + " -> Confirmed");
        } else {
            System.out.println("[Cancel] Undo skipped — prior state was " + priorState);
        }
    }

    @Override
    public String description() {
        return "CancelBooking id=" + bookingId;
    }
}
