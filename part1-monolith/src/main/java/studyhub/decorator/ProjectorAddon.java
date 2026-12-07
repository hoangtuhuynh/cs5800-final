package studyhub.decorator;

public class ProjectorAddon extends RoomServiceDecorator {

    public ProjectorAddon(RoomService wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Projector";
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 5.0;
    }
}
