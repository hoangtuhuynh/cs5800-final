package studyhub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import studyhub.command.BookRoomCommand;
import studyhub.command.CommandInvoker;
import studyhub.decorator.BasicRoomService;
import studyhub.factory.RoomFactory;
import studyhub.model.BookingRequest;
import studyhub.model.RoomType;
import studyhub.model.UserRole;
import studyhub.observer.BookingSubject;
import studyhub.pricing.StudentPricing;
import studyhub.repository.InMemoryBookingRepository;
import studyhub.repository.InMemoryRoomRepository;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandInvokerTest {

    private InMemoryRoomRepository rooms;
    private InMemoryBookingRepository bookings;
    private BookingSubject subject;
    private CommandInvoker invoker;

    @BeforeEach
    void setUp() {
        rooms = new InMemoryRoomRepository();
        bookings = new InMemoryBookingRepository();
        subject = new BookingSubject();
        invoker = new CommandInvoker();
        rooms.save(new RoomFactory().createRoom(RoomType.QUIET, "Q1", "Quiet"));
    }

    @Test
    void executeAndUndoBook() {
        BookingRequest req = new BookingRequest.Builder()
                .userId("u1")
                .roomId("Q1")
                .start(LocalDateTime.of(2026, 5, 1, 10, 0))
                .end(LocalDateTime.of(2026, 5, 1, 11, 0))
                .role(UserRole.STUDENT)
                .build();
        BookRoomCommand cmd = new BookRoomCommand(
                rooms, bookings, subject, req, new BasicRoomService("Quiet"), new StudentPricing());
        invoker.execute(cmd);
        assertEquals(1, bookings.findAll().size());
        assertFalse(rooms.findById("Q1").orElseThrow().isAvailable());

        assertTrue(invoker.undo());
        assertEquals(0, bookings.findAll().size());
        assertTrue(rooms.findById("Q1").orElseThrow().isAvailable());
    }

    @Test
    void undoEmptyReturnsFalse() {
        assertFalse(invoker.undo());
    }
}
