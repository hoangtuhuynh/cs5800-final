package studyhub.decorator;

public class BasicRoomService implements RoomService {

    private final String roomName;

    public BasicRoomService(String roomName) {
        this.roomName = roomName;
    }

    @Override
    public String getDescription() {
        return "Basic booking for " + roomName;
    }

    @Override
    public double getCost() {
        return 0.0;
    }
}
