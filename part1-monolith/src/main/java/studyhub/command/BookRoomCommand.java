package studyhub.command;

import studyhub.decorator.RoomService;
import studyhub.model.Booking;
import studyhub.model.BookingRequest;
import studyhub.model.Room;
import studyhub.observer.BookingSubject;
import studyhub.pricing.PricingContext;
import studyhub.pricing.PricingStrategy;
import studyhub.repository.InMemoryBookingRepository;
import studyhub.repository.InMemoryRoomRepository;

/**
 * Command — book a room (undo restores availability and removes booking).
 */
public class BookRoomCommand implements Command {

    private final InMemoryRoomRepository rooms;
    private final InMemoryBookingRepository bookings;
    private final BookingSubject subject;
    private final BookingRequest request;
    private final RoomService service;
    private final PricingStrategy pricingStrategy;
    private Booking created;

    public BookRoomCommand(InMemoryRoomRepository rooms,
                           InMemoryBookingRepository bookings,
                           BookingSubject subject,
                           BookingRequest request,
                           RoomService service,
                           PricingStrategy pricingStrategy) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.subject = subject;
        this.request = request;
        this.service = service;
        this.pricingStrategy = pricingStrategy;
    }

    @Override
    public void execute() {
        Room room = rooms.findById(request.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown room: " + request.getRoomId()));
        if (!room.isAvailable()) {
            throw new IllegalStateException("Room " + room.getId() + " is not available");
        }
        PricingContext ctx = new PricingContext(pricingStrategy);
        double price = ctx.price(room, request, service.getCost());
        created = new Booking(
                request.getUserId(),
                request.getRoomId(),
                request.getStart(),
                request.getEnd(),
                request.getRole(),
                service.getDescription(),
                price
        );
        created.submit();
        room.setAvailable(false);
        bookings.save(created);
        subject.notifyObservers("BOOKED", room.getId(),
                "Booking " + created.getId() + " for " + request.getUserId()
                        + " price=" + String.format("%.2f", price));
        System.out.println("[Book] Created " + created);
    }

    @Override
    public void undo() {
        if (created == null) {
            return;
        }
        rooms.findById(created.getRoomId()).ifPresent(room -> room.setAvailable(true));
        bookings.remove(created.getId());
        subject.notifyObservers("ROOM_FREED", created.getRoomId(),
                "Undo booking " + created.getId());
        System.out.println("[Book] Undone booking " + created.getId());
        created = null;
    }

    public Booking getCreated() {
        return created;
    }

    @Override
    public String description() {
        return "BookRoom user=" + request.getUserId() + " room=" + request.getRoomId();
    }
}
