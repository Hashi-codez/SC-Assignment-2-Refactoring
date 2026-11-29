package com.uet.legacy.payment;

import java.util.Map;

public class CreditCardPayment implements PaymentStrategy {

    private static final int CARD_LENGTH = 16;

    @Override
    public PaymentResult pay(Map<String, Object> order, double amount) {
        String cardNumber = (String) order.getOrDefault("cardNumber", "");
        if (cardNumber.length() == CARD_LENGTH && cardNumber.matches("\\d+")) {
            System.out.println("Processing credit card payment of PKR " + amount);
            return PaymentResult.paid();
        }
        System.out.println("Card declined: Must be 16 digits.");
        return PaymentResult.failed();
    }
}
