package studyhub.pricing;

import studyhub.config.StudyHubConfig;
import studyhub.model.BookingRequest;
import studyhub.model.Room;

public class StudentPricing implements PricingStrategy {

    private static final double STUDENT_DISCOUNT = 0.85;

    @Override
    public double calculate(Room room, BookingRequest request, double addonCost) {
        double base = StudyHubConfig.getInstance().getBaseHourlyRate()
                * room.typeMultiplier()
                * request.durationHours();
        return (base + addonCost) * STUDENT_DISCOUNT;
    }

    @Override
    public String name() {
        return "StudentPricing (15% off)";
    }
}
