package studyhub.model;

public abstract class Room {

    private final String id;
    private final String name;
    private final RoomType type;
    private final int capacity;
    private boolean available;

    protected Room(String id, String name, RoomType type, int capacity) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.available = true;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public RoomType getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public abstract double typeMultiplier();

    @Override
    public String toString() {
        return type + " room '" + name + "' [" + id + "] cap=" + capacity
                + " available=" + available;
    }
}
