package com.uet.legacy.notification;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Looks up a NotificationService by channel name (EMAIL, SMS, ...). */
public class NotificationRegistry {

    private final Map<String, NotificationService> services = new HashMap<>();

    public static NotificationRegistry withDefaults() {
        NotificationRegistry registry = new NotificationRegistry();
        registry.register("EMAIL", new EmailNotificationService());
        registry.register("SMS", new SmsNotificationService());
        return registry;
    }

    public void register(String channel, NotificationService service) {
        services.put(channel, service);
    }

    public Optional<NotificationService> find(String channel) {
        return Optional.ofNullable(services.get(channel));
    }
}
