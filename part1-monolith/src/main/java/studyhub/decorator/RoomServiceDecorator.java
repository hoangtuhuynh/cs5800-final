package studyhub.decorator;

public abstract class RoomServiceDecorator implements RoomService {

    protected final RoomService wrapped;

    protected RoomServiceDecorator(RoomService wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription();
    }

    @Override
    public double getCost() {
        return wrapped.getCost();
    }
}
