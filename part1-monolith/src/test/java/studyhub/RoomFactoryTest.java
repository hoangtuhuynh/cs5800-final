package studyhub;

import org.junit.jupiter.api.Test;
import studyhub.factory.RoomFactory;
import studyhub.model.GroupRoom;
import studyhub.model.MultimediaRoom;
import studyhub.model.QuietRoom;
import studyhub.model.Room;
import studyhub.model.RoomType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomFactoryTest {

    private final RoomFactory factory = new RoomFactory();

    @Test
    void createsQuietRoom() {
        Room room = factory.createRoom(RoomType.QUIET, "Q1", "Quiet");
        assertInstanceOf(QuietRoom.class, room);
        assertEquals(RoomType.QUIET, room.getType());
        assertEquals(1.0, room.typeMultiplier());
    }

    @Test
    void createsGroupRoom() {
        Room room = factory.createRoom(RoomType.GROUP, "G1", "Group", 10);
        assertInstanceOf(GroupRoom.class, room);
        assertEquals(10, room.getCapacity());
        assertEquals(1.25, room.typeMultiplier());
    }

    @Test
    void createsMultimediaRoom() {
        Room room = factory.createRoom(RoomType.MULTIMEDIA, "M1", "Media");
        assertInstanceOf(MultimediaRoom.class, room);
        assertTrue(room.isAvailable());
        assertEquals(1.5, room.typeMultiplier());
    }
}
