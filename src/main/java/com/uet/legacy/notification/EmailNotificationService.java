package com.uet.legacy.notification;

import java.util.Map;

public class EmailNotificationService implements NotificationService {

    @Override
    public void send(Map<String, Object> order, String email, double amount) {
        System.out.println("[EMAIL DISPATCHED] To: " + email + " | Your order of PKR "
                + String.format("%.2f", amount) + " is confirmed!");
    }
}
