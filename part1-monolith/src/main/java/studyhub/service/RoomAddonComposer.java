package studyhub.service;

import studyhub.decorator.BasicRoomService;
import studyhub.decorator.CateringAddon;
import studyhub.decorator.ProjectorAddon;
import studyhub.decorator.RoomService;
import studyhub.decorator.WhiteboardAddon;

/**
 * Builds the decorated RoomService stack from addon flags.
 * Extracted from StudyHubFacade so booking orchestration stays readable.
 */
public final class RoomAddonComposer {

    private RoomAddonComposer() {
    }

    public static RoomService compose(String roomName, boolean projector, boolean whiteboard, boolean catering) {
        RoomService service = new BasicRoomService(roomName);
        if (projector) {
            service = new ProjectorAddon(service);
        }
        if (whiteboard) {
            service = new WhiteboardAddon(service);
        }
        if (catering) {
            service = new CateringAddon(service);
        }
        return service;
    }
}
