package studyhub.state;

import studyhub.model.Booking;

public class IdleState implements BookingState {

    @Override
    public String name() {
        return "Idle";
    }

    @Override
    public void submit(Booking booking) {
        booking.setState(new PendingState());
        System.out.println("[State] Idle -> Pending");
    }

    @Override
    public void confirm(Booking booking) {
        throw new IllegalStateException("Cannot confirm an idle booking; submit first");
    }

    @Override
    public void checkIn(Booking booking) {
        throw new IllegalStateException("Cannot check in while Idle");
    }

    @Override
    public void complete(Booking booking) {
        throw new IllegalStateException("Cannot complete while Idle");
    }

    @Override
    public void cancel(Booking booking) {
        booking.setState(new CancelledState());
        System.out.println("[State] Idle -> Cancelled");
    }
}
