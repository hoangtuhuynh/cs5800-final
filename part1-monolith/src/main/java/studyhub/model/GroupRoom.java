package studyhub.model;

public class GroupRoom extends Room {

    public GroupRoom(String id, String name, int capacity) {
        super(id, name, RoomType.GROUP, capacity);
    }

    @Override
    public double typeMultiplier() {
        return 1.25;
    }
}
