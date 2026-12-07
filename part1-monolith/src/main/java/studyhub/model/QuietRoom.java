package studyhub.model;

public class QuietRoom extends Room {

    public QuietRoom(String id, String name, int capacity) {
        super(id, name, RoomType.QUIET, capacity);
    }

    @Override
    public double typeMultiplier() {
        return 1.0;
    }
}
