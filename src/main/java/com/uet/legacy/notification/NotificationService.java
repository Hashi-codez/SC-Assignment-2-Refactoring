package com.uet.legacy.notification;

import java.util.Map;

/** Abstraction for telling the customer their order is confirmed. */
public interface NotificationService {
    void send(Map<String, Object> order, String email, double amount);
}
