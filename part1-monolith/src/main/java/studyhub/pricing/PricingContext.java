package studyhub.pricing;

import studyhub.model.BookingRequest;
import studyhub.model.Room;
import studyhub.model.UserRole;

public class PricingContext {

    private PricingStrategy strategy;

    public PricingContext(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    public PricingStrategy getStrategy() {
        return strategy;
    }

    public double price(Room room, BookingRequest request, double addonCost) {
        System.out.println("[Pricing] Using " + strategy.name());
        return strategy.calculate(room, request, addonCost);
    }

    public static PricingStrategy forRole(UserRole role) {
        return role == UserRole.FACULTY ? new FacultyPricing() : new StudentPricing();
    }
}
