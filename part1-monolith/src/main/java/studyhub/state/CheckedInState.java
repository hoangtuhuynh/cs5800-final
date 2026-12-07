package studyhub.state;

import studyhub.model.Booking;

public class CheckedInState implements BookingState {

    @Override
    public String name() {
        return "CheckedIn";
    }

    @Override
    public void confirm(Booking booking) {
        throw new IllegalStateException("Already checked in");
    }

    @Override
    public void checkIn(Booking booking) {
        throw new IllegalStateException("Already CheckedIn");
    }

    @Override
    public void complete(Booking booking) {
        booking.setState(new CompletedState());
        System.out.println("[State] CheckedIn -> Completed");
    }

    @Override
    public void cancel(Booking booking) {
        throw new IllegalStateException("Cannot cancel after check-in; complete the session");
    }
}
