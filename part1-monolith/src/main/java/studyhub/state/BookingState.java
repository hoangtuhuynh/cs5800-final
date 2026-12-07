package studyhub.state;

import studyhub.model.Booking;

/**
 * State — booking lifecycle transitions.
 */
public interface BookingState {
    String name();

    default void submit(Booking booking) {
        throw new IllegalStateException("Cannot submit from state " + name());
    }

    void confirm(Booking booking);
    void checkIn(Booking booking);
    void complete(Booking booking);
    void cancel(Booking booking);
}
