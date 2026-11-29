package com.uet.legacy.payment;

import java.util.Map;

/** Strategy interface: one implementation per payment method. */
public interface PaymentStrategy {
    PaymentResult pay(Map<String, Object> order, double amount);
}
