package studyhub;

import studyhub.command.CommandInvoker;
import studyhub.config.StudyHubConfig;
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
import studyhub.service.BookingApplicationService;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Facade — thin single entry point used by Driver and acceptance tests.
 * Booking lifecycle work is delegated to {@link BookingApplicationService}.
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
    private final BookingApplicationService bookingService;

    public StudyHubFacade() {
        subject.attach(waitlist);
        subject.attach(emailNotifier);
        this.bookingService = new BookingApplicationService(rooms, bookings, subject, invoker);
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

    public Booking book(BookingRequest request, boolean projector, boolean whiteboard, boolean catering) {
        return book(request, projector, whiteboard, catering, PricingContext.forRole(request.getRole()));
    }

    public Booking book(BookingRequest request, boolean projector, boolean whiteboard,
                        boolean catering, PricingStrategy strategy) {
        return bookingService.book(request, projector, whiteboard, catering, strategy);
    }

    public Booking bookWithPeakPricing(BookingRequest request, boolean projector,
                                       boolean whiteboard, boolean catering) {
        return book(request, projector, whiteboard, catering, new PeakHourPricing());
    }

    public void cancel(String bookingId) {
        bookingService.cancel(bookingId);
    }

    public boolean undo() {
        return bookingService.undo();
    }

    public void checkIn(String bookingId) {
        bookingService.checkIn(bookingId);
    }

    public void complete(String bookingId) {
        bookingService.complete(bookingId);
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
}
