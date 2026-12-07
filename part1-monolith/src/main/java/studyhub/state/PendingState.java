package studyhub.state;

import studyhub.model.Booking;

public class PendingState implements BookingState {

    @Override
    public String name() {
        return "Pending";
    }

    @Override
    public void confirm(Booking booking) {
        booking.setState(new ConfirmedState());
        System.out.println("[State] Pending -> Confirmed");
    }

    @Override
    public void checkIn(Booking booking) {
        throw new IllegalStateException("Cannot check in while Pending; confirm first");
    }

    @Override
    public void complete(Booking booking) {
        throw new IllegalStateException("Cannot complete while Pending");
    }

    @Override
    public void cancel(Booking booking) {
        booking.setState(new CancelledState());
        System.out.println("[State] Pending -> Cancelled");
    }
}
