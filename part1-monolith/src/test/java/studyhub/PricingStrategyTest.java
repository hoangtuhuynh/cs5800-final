package studyhub;

import org.junit.jupiter.api.Test;
import studyhub.factory.RoomFactory;
import studyhub.model.BookingRequest;
import studyhub.model.Room;
import studyhub.model.RoomType;
import studyhub.model.UserRole;
import studyhub.pricing.FacultyPricing;
import studyhub.pricing.PeakHourPricing;
import studyhub.pricing.PricingContext;
import studyhub.pricing.StudentPricing;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PricingStrategyTest {

    private final Room room = new RoomFactory().createRoom(RoomType.GROUP, "G1", "Pod");

    private BookingRequest request(UserRole role, int hour) {
        LocalDateTime start = LocalDateTime.of(2026, 5, 1, hour, 0);
        return new BookingRequest.Builder()
                .userId("u1")
                .roomId("G1")
                .start(start)
                .end(start.plusHours(2))
                .role(role)
                .build();
    }

    @Test
    void studentPricingAppliesDiscount() {
        double price = new StudentPricing().calculate(room, request(UserRole.STUDENT, 10), 0);
        // base 10 * 1.25 * 2 = 25; * 0.85 = 21.25
        assertEquals(21.25, price, 0.001);
    }

    @Test
    void facultyPricingCheaperThanStudent() {
        BookingRequest req = request(UserRole.FACULTY, 10);
        double student = new StudentPricing().calculate(room, req, 5);
        double faculty = new FacultyPricing().calculate(room, req, 5);
        assertTrue(faculty < student);
    }

    @Test
    void peakHourAppliesSurcharge() {
        PeakHourPricing peak = new PeakHourPricing();
        double offPeak = peak.calculate(room, request(UserRole.STUDENT, 9), 0);
        double onPeak = peak.calculate(room, request(UserRole.STUDENT, 12), 0);
        assertEquals(offPeak * 1.4, onPeak, 0.001);
    }

    @Test
    void pricingContextSelectsByRole() {
        assertEquals("FacultyPricing (30% off)", PricingContext.forRole(UserRole.FACULTY).name());
        assertEquals("StudentPricing (15% off)", PricingContext.forRole(UserRole.STUDENT).name());
    }
}
