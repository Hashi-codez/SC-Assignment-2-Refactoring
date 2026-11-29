package com.uet.legacy.payment;

import java.util.Map;

public class CashOnDeliveryPayment implements PaymentStrategy {

    private static final double MAX_AMOUNT = 25000;

    @Override
    public PaymentResult pay(Map<String, Object> order, double amount) {
        if (amount > MAX_AMOUNT) {
            System.out.println("Cash on delivery not allowed for orders above PKR 25,000.");
            return PaymentResult.failed();
        }
        return PaymentResult.pending();
    }
}
