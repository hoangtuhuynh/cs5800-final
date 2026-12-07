package studyhub.observer;

/**
 * Observer — notified when booking events occur (e.g. room freed).
 */
public interface BookingObserver {
    void update(String event, String roomId, String details);
}
