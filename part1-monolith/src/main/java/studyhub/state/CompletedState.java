package studyhub.state;

import studyhub.model.Booking;

public class CompletedState implements BookingState {

    @Override
    public String name() {
        return "Completed";
    }

    @Override
    public void confirm(Booking booking) {
        throw new IllegalStateException("Booking already Completed");
    }

    @Override
    public void checkIn(Booking booking) {
        throw new IllegalStateException("Booking already Completed");
    }

    @Override
    public void complete(Booking booking) {
        throw new IllegalStateException("Already Completed");
    }

    @Override
    public void cancel(Booking booking) {
        throw new IllegalStateException("Cannot cancel a Completed booking");
    }
}
