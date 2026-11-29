package com.uet.legacy.payment;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Looks up a PaymentStrategy by name. New payment methods are added with register(),
 * so the engine never needs to change (Open/Closed Principle).
 */
public class PaymentRegistry {

    private final Map<String, PaymentStrategy> strategies = new HashMap<>();

    public static PaymentRegistry withDefaults() {
        PaymentRegistry registry = new PaymentRegistry();
        registry.register("CREDIT_CARD", new CreditCardPayment());
        registry.register("EASYPAISA", new EasyPaisaPayment());
        registry.register("CASH_ON_DELIVERY", new CashOnDeliveryPayment());
        return registry;
    }

    public void register(String methodName, PaymentStrategy strategy) {
        strategies.put(methodName, strategy);
    }

    public Optional<PaymentStrategy> find(String methodName) {
        return Optional.ofNullable(strategies.get(methodName));
    }
}
