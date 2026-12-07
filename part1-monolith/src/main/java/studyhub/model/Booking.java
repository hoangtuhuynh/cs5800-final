package studyhub.model;

import studyhub.state.BookingState;
import studyhub.state.IdleState;

import java.time.LocalDateTime;
import java.util.UUID;

public class Booking {

    private final String id;
    private final String userId;
    private final String roomId;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final UserRole role;
    private final String serviceDescription;
    private final double price;
    private BookingState state;

    public Booking(String userId, String roomId, LocalDateTime start, LocalDateTime end,
                   UserRole role, String serviceDescription, double price) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.userId = userId;
        this.roomId = roomId;
        this.start = start;
        this.end = end;
        this.role = role;
        this.serviceDescription = serviceDescription;
        this.price = price;
        this.state = new IdleState();
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getRoomId() {
        return roomId;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public UserRole getRole() {
        return role;
    }

    public String getServiceDescription() {
        return serviceDescription;
    }

    public double getPrice() {
        return price;
    }

    public BookingState getState() {
        return state;
    }

    public String getStateName() {
        return state.name();
    }

    public void setState(BookingState state) {
        this.state = state;
    }

    public void submit() {
        state.submit(this);
    }

    public void confirm() {
        state.confirm(this);
    }

    public void checkIn() {
        state.checkIn(this);
    }

    public void complete() {
        state.complete(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    @Override
    public String toString() {
        return "Booking{" + id + " user=" + userId + " room=" + roomId
                + " state=" + state.name() + " price=" + String.format("%.2f", price)
                + " svc='" + serviceDescription + "'}";
    }
}
