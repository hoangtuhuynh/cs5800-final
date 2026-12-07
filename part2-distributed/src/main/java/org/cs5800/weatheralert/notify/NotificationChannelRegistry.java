package org.cs5800.weatheralert.notify;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Resolves Strategy implementations by channel name.
 */
@Component
public class NotificationChannelRegistry {

    private final Map<String, NotificationChannel> channels;

    public NotificationChannelRegistry(List<NotificationChannel> channelList) {
        this.channels = channelList.stream()
                .collect(Collectors.toMap(
                        c -> c.name().toUpperCase(Locale.ROOT),
                        Function.identity()));
    }

    public NotificationChannel resolve(String channelName) {
        if (channelName == null) {
            throw new IllegalArgumentException("channel is required");
        }
        NotificationChannel channel = channels.get(channelName.toUpperCase(Locale.ROOT));
        if (channel == null) {
            throw new IllegalArgumentException("Unknown channel: " + channelName
                    + " (supported: " + channels.keySet() + ")");
        }
        return channel;
    }
}
