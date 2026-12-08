package studyhub;

import org.junit.jupiter.api.Test;
import studyhub.decorator.RoomService;
import studyhub.service.RoomAddonComposer;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomAddonComposerTest {

    @Test
    void stacksSelectedAddons() {
        RoomService service = RoomAddonComposer.compose("Pod A", true, true, false);
        String description = service.getDescription();
        assertTrue(description.contains("Projector"));
        assertTrue(description.contains("Whiteboard"));
        assertTrue(service.getCost() > 0);
    }
}
