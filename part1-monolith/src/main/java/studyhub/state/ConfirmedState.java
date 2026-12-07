package studyhub.state;

import studyhub.model.Booking;

public class ConfirmedState implements BookingState {

    @Override
    public String name() {
        return "Confirmed";
    }

    @Override
    public void confirm(Booking booking) {
        throw new IllegalStateException("Already Confirmed");
    }

    @Override
    public void checkIn(Booking booking) {
        booking.setState(new CheckedInState());
        System.out.println("[State] Confirmed -> CheckedIn");
    }

    @Override
    public void complete(Booking booking) {
        throw new IllegalStateException("Must check in before completing");
    }

    @Override
    public void cancel(Booking booking) {
        booking.setState(new CancelledState());
        System.out.println("[State] Confirmed -> Cancelled");
    }
}
