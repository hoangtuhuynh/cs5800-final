package studyhub.observer;

/**
 * EmailNotifier stand-in — prints console notifications.
 */
public class ConsoleNotifier implements BookingObserver {

    private final String channel;

    public ConsoleNotifier() {
        this("EMAIL");
    }

    public ConsoleNotifier(String channel) {
        this.channel = channel;
    }

    @Override
    public void update(String event, String roomId, String details) {
        System.out.println("[Notifier/" + channel + "] event=" + event
                + " room=" + roomId + " :: " + details);
    }
}
