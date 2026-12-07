package studyhub.decorator;

public class WhiteboardAddon extends RoomServiceDecorator {

    public WhiteboardAddon(RoomService wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Whiteboard";
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 2.0;
    }
}
