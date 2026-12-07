package studyhub.factory;

import studyhub.config.StudyHubConfig;
import studyhub.model.GroupRoom;
import studyhub.model.MultimediaRoom;
import studyhub.model.QuietRoom;
import studyhub.model.Room;
import studyhub.model.RoomType;

/**
 * Factory Method — creates QuietRoom / GroupRoom / MultimediaRoom by type.
 */
public class RoomFactory {

    public Room createRoom(RoomType type, String id, String name) {
        StudyHubConfig config = StudyHubConfig.getInstance();
        return switch (type) {
            case QUIET -> new QuietRoom(id, name, config.getDefaultQuietCapacity());
            case GROUP -> new GroupRoom(id, name, config.getDefaultGroupCapacity());
            case MULTIMEDIA -> new MultimediaRoom(id, name, config.getDefaultMultimediaCapacity());
        };
    }

    public Room createRoom(RoomType type, String id, String name, int capacity) {
        return switch (type) {
            case QUIET -> new QuietRoom(id, name, capacity);
            case GROUP -> new GroupRoom(id, name, capacity);
            case MULTIMEDIA -> new MultimediaRoom(id, name, capacity);
        };
    }
}
