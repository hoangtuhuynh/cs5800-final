package studyhub.state;

import studyhub.model.Booking;

public class CancelledState implements BookingState {

    @Override
    public String name() {
        return "Cancelled";
    }

    @Override
    public void confirm(Booking booking) {
        throw new IllegalStateException("Booking was Cancelled");
    }

    @Override
    public void checkIn(Booking booking) {
        throw new IllegalStateException("Booking was Cancelled");
    }

    @Override
    public void complete(Booking booking) {
        throw new IllegalStateException("Booking was Cancelled");
    }

    @Override
    public void cancel(Booking booking) {
        throw new IllegalStateException("Already Cancelled");
    }
}
