package studyhub.decorator;

public class CateringAddon extends RoomServiceDecorator {

    public CateringAddon(RoomService wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Catering";
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + 15.0;
    }
}
