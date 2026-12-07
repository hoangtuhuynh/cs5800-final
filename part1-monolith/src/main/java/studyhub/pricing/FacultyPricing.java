package studyhub.pricing;

import studyhub.config.StudyHubConfig;
import studyhub.model.BookingRequest;
import studyhub.model.Room;

public class FacultyPricing implements PricingStrategy {

    private static final double FACULTY_DISCOUNT = 0.70;

    @Override
    public double calculate(Room room, BookingRequest request, double addonCost) {
        double base = StudyHubConfig.getInstance().getBaseHourlyRate()
                * room.typeMultiplier()
                * request.durationHours();
        return (base + addonCost) * FACULTY_DISCOUNT;
    }

    @Override
    public String name() {
        return "FacultyPricing (30% off)";
    }
}
