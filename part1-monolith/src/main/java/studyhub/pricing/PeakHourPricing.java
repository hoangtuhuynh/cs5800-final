package studyhub.pricing;

import studyhub.config.StudyHubConfig;
import studyhub.model.BookingRequest;
import studyhub.model.Room;

/**
 * Peak hours (11–14 and 17–20) get a surcharge; otherwise standard rate.
 */
public class PeakHourPricing implements PricingStrategy {

    private static final double PEAK_MULTIPLIER = 1.4;

    @Override
    public double calculate(Room room, BookingRequest request, double addonCost) {
        double base = StudyHubConfig.getInstance().getBaseHourlyRate()
                * room.typeMultiplier()
                * request.durationHours();
        double subtotal = base + addonCost;
        if (isPeak(request.getStart().getHour())) {
            return subtotal * PEAK_MULTIPLIER;
        }
        return subtotal;
    }

    private boolean isPeak(int hour) {
        return (hour >= 11 && hour < 14) || (hour >= 17 && hour < 20);
    }

    @Override
    public String name() {
        return "PeakHourPricing (1.4x in peak windows)";
    }
}
