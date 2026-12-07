package studyhub.pricing;

import studyhub.model.BookingRequest;
import studyhub.model.Room;

/**
 * Strategy — interchangeable pricing algorithms.
 */
public interface PricingStrategy {
    double calculate(Room room, BookingRequest request, double addonCost);
    String name();
}
