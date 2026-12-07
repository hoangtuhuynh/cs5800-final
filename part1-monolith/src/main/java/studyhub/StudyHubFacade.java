package studyhub;

import studyhub.command.BookRoomCommand;
import studyhub.command.CancelBookingCommand;
import studyhub.command.CommandInvoker;
import studyhub.config.StudyHubConfig;
import studyhub.decorator.BasicRoomService;
import studyhub.decorator.CateringAddon;
import studyhub.decorator.ProjectorAddon;
import studyhub.decorator.RoomService;
import studyhub.decorator.WhiteboardAddon;
import studyhub.factory.RoomFactory;
import studyhub.model.Booking;
import studyhub.model.BookingRequest;
import studyhub.model.Room;
import studyhub.model.RoomType;
import studyhub.observer.BookingSubject;
import studyhub.observer.ConsoleNotifier;
import studyhub.observer.WaitlistService;
import studyhub.pricing.PeakHourPricing;
import studyhub.pricing.PricingContext;
import studyhub.pricing.PricingStrategy;
import studyhub.repository.InMemoryBookingRepository;
import studyhub.repository.InMemoryRoomRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Facade — single entry point used by Driver and acceptance tests.
 */
public class StudyHubFacade {

    private final StudyHubConfig config = StudyHubConfig.getInstance();
    private final RoomFactory roomFactory = new RoomFactory();
    private final InMemoryRoomRepository rooms = new InMemoryRoomRepository();
    private final InMemoryBookingRepository bookings = new InMemoryBookingRepository();
    private final BookingSubject subject = new BookingSubject();
    private final WaitlistService waitlist = new WaitlistService();
    private final ConsoleNotifier emailNotifier = new ConsoleNotifier("EMAIL");
    private final CommandInvoker invoker = new CommandInvoker();

    public StudyHubFacade() {
        subject.attach(waitlist);
        subject.attach(emailNotifier);
        System.out.println("[Facade] Ready — " + config);
    }

    public StudyHubConfig getConfig() {
        return config;
    }

    public WaitlistService getWaitlist() {
        return waitlist;
    }

    public CommandInvoker getInvoker() {
        return invoker;
    }

    public Room registerRoom(RoomType type, String id, String name) {
        Room room = roomFactory.createRoom(type, id, name);
        rooms.save(room);
        System.out.println("[Facade] Registered " + room);
        return room;
    }

    public Room registerRoom(RoomType type, String id, String name, int capacity) {
        Room room = roomFactory.createRoom(type, id, name, capacity);
        rooms.save(room);
        System.out.println("[Facade] Registered " + room);
        return room;
    }

    public void joinWaitlist(String roomId, String userId) {
        waitlist.join(roomId, userId);
    }

    /**
     * Book with optional add-ons. Add-on flags: projector, whiteboard, catering.
     */
    public Booking book(BookingRequest request, boolean projector, boolean whiteboard, boolean catering) {
        return book(request, projector, whiteboard, catering, PricingContext.forRole(request.getRole()));
    }

    public Booking book(BookingRequest request, boolean projector, boolean whiteboard,
                        boolean catering, PricingStrategy strategy) {
        RoomService service = new BasicRoomService(
                rooms.findById(request.getRoomId()).map(Room::getName).orElse(request.getRoomId()));
        if (projector) {
            service = new ProjectorAddon(service);
        }
        if (whiteboard) {
            service = new WhiteboardAddon(service);
        }
        if (catering) {
            service = new CateringAddon(service);
        }
        System.out.println("[Facade] Service: " + service.getDescription()
                + " (addon $" + String.format("%.2f", service.getCost()) + ")");

        BookRoomCommand cmd = new BookRoomCommand(
                rooms, bookings, subject, request, service, strategy);
        invoker.execute(cmd);
        Booking booking = cmd.getCreated();
        booking.confirm();
        return booking;
    }

    /** Book using PeakHourPricing regardless of role. */
    public Booking bookWithPeakPricing(BookingRequest request, boolean projector,
                                       boolean whiteboard, boolean catering) {
        return book(request, projector, whiteboard, catering, new PeakHourPricing());
    }

    public void cancel(String bookingId) {
        CancelBookingCommand cmd = new CancelBookingCommand(rooms, bookings, subject, bookingId);
        invoker.execute(cmd);
    }

    public boolean undo() {
        return invoker.undo();
    }

    public void checkIn(String bookingId) {
        Booking booking = requireBooking(bookingId);
        booking.checkIn();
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

    public List<Booking> listBookings() {
        return new ArrayList<>(bookings.findAll());
    }

    public Collection<Room> listRooms() {
        return rooms.findAll();
    }

    public Optional<Booking> findBooking(String id) {
        return bookings.findById(id);
    }

    public Optional<Room> findRoom(String id) {
        return rooms.findById(id);
    }

    private Booking requireBooking(String bookingId) {
        return bookings.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown booking: " + bookingId));
    }
}
