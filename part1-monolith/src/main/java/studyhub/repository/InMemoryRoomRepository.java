package studyhub.repository;

import studyhub.model.Room;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomRepository {

    private final Map<String, Room> rooms = new LinkedHashMap<>();

    public void save(Room room) {
        rooms.put(room.getId(), room);
    }

    public Optional<Room> findById(String id) {
        return Optional.ofNullable(rooms.get(id));
    }

    public Collection<Room> findAll() {
        return rooms.values();
    }

    public void clear() {
        rooms.clear();
    }
}
