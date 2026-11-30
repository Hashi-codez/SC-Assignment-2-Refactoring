package com.uet.legacy;

import com.uet.legacy.notification.NotificationRegistry;
import com.uet.legacy.payment.PaymentRegistry;
import com.uet.legacy.payment.PaymentResult;
import com.uet.legacy.payment.PaymentStrategy;
import com.uet.legacy.pricing.DiscountCalculator;
import com.uet.legacy.pricing.TaxCalculator;
import com.uet.legacy.repository.FileOrderRepository;
import com.uet.legacy.repository.OrderRepository;
import com.uet.legacy.validation.OrderValidator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Refactored billing engine. It only COORDINATES the steps; every real job is
 * done by a small, focused collaborator (Single Responsibility Principle).
 */
public class OrderBillingEngine {

    private final OrderValidator validator;
    private final DiscountCalculator discountCalculator;
    private final TaxCalculator taxCalculator;
    private final PaymentRegistry payments;
    private final NotificationRegistry notifications;
    private final OrderRepository repository;

    /** Default wiring - keeps the public API identical to the legacy class. */
    public OrderBillingEngine() {
        this(new OrderValidator(), new DiscountCalculator(), new TaxCalculator(),
                PaymentRegistry.withDefaults(), NotificationRegistry.withDefaults(),
                new FileOrderRepository("order_audit.log"));
    }

    /** Dependency injection constructor - used for tests and extensions. */
    public OrderBillingEngine(OrderValidator validator, DiscountCalculator discountCalculator,
            TaxCalculator taxCalculator, PaymentRegistry payments,
            NotificationRegistry notifications, OrderRepository repository) {
        this.validator = validator;
        this.discountCalculator = discountCalculator;
        this.taxCalculator = taxCalculator;
        this.payments = payments;
        this.notifications = notifications;
        this.repository = repository;
    }

    @SuppressWarnings("unchecked")
    public boolean processOrder(Map<String, Object> order) {
        Optional<String> error = validator.validate(order);
        if (error.isPresent()) {
            System.out.println(error.get());
            return false;
        }

        List<Map<String, Object>> items = (List<Map<String, Object>>) order.get("items");
        double rawTotal = 0.0;
        for (Map<String, Object> item : items) {
            rawTotal += (double) item.get("price") * (int) item.get("quantity");
        }

        String customerType = (String) order.getOrDefault("customerType", "REGULAR");
        double netAmount = rawTotal - discountCalculator.calculate(customerType, rawTotal, items.size());

        String country = (String) order.getOrDefault("country", "PK");
        double payableAmount = netAmount + taxCalculator.calculate(country, netAmount);

        String paymentMethod = (String) order.getOrDefault("paymentMethod", "CASH");
        Optional<PaymentStrategy> strategy = payments.find(paymentMethod);
        if (!strategy.isPresent()) {
            System.out.println("Error: Unsupported payment method: " + paymentMethod);
            return false;
        }
        PaymentResult result = strategy.get().pay(order, payableAmount);
        if (!result.isSuccess()) {
            return false;
        }

        String email = (String) order.get("customerEmail");
        repository.save(email, payableAmount, result.getStatus());

        String channel = (String) order.getOrDefault("notifyChannel", "EMAIL");
        notifications.find(channel).ifPresent(n -> n.send(order, email, payableAmount));
        return true;
    }

    // Kept so existing callers/tests that redirect the log file still work.
    public void setLogFilePath(String logFilePath) {
        ((FileOrderRepository) repository).setFilePath(logFilePath);
    }

    public String getLogFilePath() {
        return ((FileOrderRepository) repository).getFilePath();
    }
}
