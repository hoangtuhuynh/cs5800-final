package studyhub.observer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * WaitlistObserver — queues interested users and notifies when a room frees.
 */
public class WaitlistService implements BookingObserver {

    private final Map<String, Queue<String>> waitlists = new HashMap<>();
    private final List<String> notifications = new ArrayList<>();

    public void join(String roomId, String userId) {
        waitlists.computeIfAbsent(roomId, k -> new LinkedList<>()).add(userId);
        System.out.println("[Waitlist] " + userId + " joined waitlist for room " + roomId);
    }

    public boolean hasWaiters(String roomId) {
        Queue<String> q = waitlists.get(roomId);
        return q != null && !q.isEmpty();
    }

    public List<String> getNotifications() {
        return List.copyOf(notifications);
    }

    @Override
    public void update(String event, String roomId, String details) {
        if (!"ROOM_FREED".equals(event)) {
            return;
        }
        Queue<String> q = waitlists.get(roomId);
        if (q == null || q.isEmpty()) {
            return;
        }
        String next = q.poll();
        String msg = "Notify " + next + ": room " + roomId + " is now available (" + details + ")";
        notifications.add(msg);
        System.out.println("[Waitlist] " + msg);
    }
}
