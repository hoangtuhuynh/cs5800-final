package studyhub.repository;

import studyhub.model.Booking;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryBookingRepository {

    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    public void save(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(bookings.get(id));
    }

    public Collection<Booking> findAll() {
        return bookings.values();
    }

    public void remove(String id) {
        bookings.remove(id);
    }

    public void clear() {
        bookings.clear();
    }
}
