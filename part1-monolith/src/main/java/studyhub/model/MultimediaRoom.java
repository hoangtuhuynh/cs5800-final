package studyhub.model;

public class MultimediaRoom extends Room {

    public MultimediaRoom(String id, String name, int capacity) {
        super(id, name, RoomType.MULTIMEDIA, capacity);
    }

    @Override
    public double typeMultiplier() {
        return 1.5;
    }
}
