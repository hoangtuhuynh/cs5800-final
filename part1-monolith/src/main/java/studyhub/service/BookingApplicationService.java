package studyhub.service;

import studyhub.command.BookRoomCommand;
import studyhub.command.CancelBookingCommand;
import studyhub.command.CommandInvoker;
import studyhub.decorator.RoomService;
import studyhub.model.Booking;
import studyhub.model.BookingRequest;
import studyhub.model.Room;
import studyhub.observer.BookingSubject;
import studyhub.pricing.PricingStrategy;
import studyhub.repository.InMemoryBookingRepository;
import studyhub.repository.InMemoryRoomRepository;

/**
 * Application service for booking lifecycle operations.
 * Keeps StudyHubFacade as a thin API while owning command execution and state transitions.
 */
public class BookingApplicationService {

    private final InMemoryRoomRepository rooms;
    private final InMemoryBookingRepository bookings;
    private final BookingSubject subject;
    private final CommandInvoker invoker;

    public BookingApplicationService(InMemoryRoomRepository rooms,
                                     InMemoryBookingRepository bookings,
                                     BookingSubject subject,
                                     CommandInvoker invoker) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.subject = subject;
        this.invoker = invoker;
    }

    public Booking book(BookingRequest request, boolean projector, boolean whiteboard,
                        boolean catering, PricingStrategy strategy) {
        String roomName = rooms.findById(request.getRoomId())
                .map(Room::getName)
                .orElse(request.getRoomId());
        RoomService service = RoomAddonComposer.compose(roomName, projector, whiteboard, catering);
        System.out.println("[BookingService] Service: " + service.getDescription()
                + " (addon $" + String.format("%.2f", service.getCost()) + ")");

        BookRoomCommand cmd = new BookRoomCommand(
                rooms, bookings, subject, request, service, strategy);
        invoker.execute(cmd);
        Booking booking = cmd.getCreated();
        booking.confirm();
        return booking;
    }

    public void cancel(String bookingId) {
        CancelBookingCommand cmd = new CancelBookingCommand(rooms, bookings, subject, bookingId);
        invoker.execute(cmd);
    }

    public boolean undo() {
        return invoker.undo();
    }

    public void checkIn(String bookingId) {
        requireBooking(bookingId).checkIn();
    }

    public void complete(String bookingId) {
        Booking booking = requireBooking(bookingId);
        booking.complete();
        rooms.findById(booking.getRoomId()).ifPresent(room -> {
            room.setAvailable(true);
            subject.notifyObservers("ROOM_FREED", room.getId(),
                    "Booking " + bookingId + " completed");
        });
    }

    private Booking requireBooking(String bookingId) {
        return bookings.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown booking: " + bookingId));
    }
}
