package studyhub;

import org.junit.jupiter.api.Test;
import studyhub.decorator.BasicRoomService;
import studyhub.decorator.CateringAddon;
import studyhub.decorator.ProjectorAddon;
import studyhub.decorator.RoomService;
import studyhub.decorator.WhiteboardAddon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecoratorTest {

    @Test
    void stacksAddonsAndCosts() {
        RoomService service = new BasicRoomService("Lab");
        service = new ProjectorAddon(service);
        service = new WhiteboardAddon(service);
        service = new CateringAddon(service);

        assertEquals(0 + 5 + 2 + 15, service.getCost(), 0.001);
        assertTrue(service.getDescription().contains("Projector"));
        assertTrue(service.getDescription().contains("Whiteboard"));
        assertTrue(service.getDescription().contains("Catering"));
    }

    @Test
    void basicServiceHasZeroAddonCost() {
        RoomService basic = new BasicRoomService("Only");
        assertEquals(0.0, basic.getCost());
        assertEquals("Basic booking for Only", basic.getDescription());
    }
}
