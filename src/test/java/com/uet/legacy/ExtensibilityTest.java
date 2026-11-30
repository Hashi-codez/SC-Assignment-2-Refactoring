package com.uet.legacy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.uet.legacy.notification.NotificationRegistry;
import com.uet.legacy.notification.NotificationService;
import com.uet.legacy.payment.PaymentRegistry;
import com.uet.legacy.payment.PaymentResult;
import com.uet.legacy.payment.PaymentStrategy;
import com.uet.legacy.pricing.DiscountCalculator;
import com.uet.legacy.pricing.TaxCalculator;
import com.uet.legacy.repository.OrderRepository;
import com.uet.legacy.validation.OrderValidator;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Written AFTER the refactor (Task 3). Proves the Open/Closed Principle:
 * a new payment method and a new notification channel are added by writing
 * NEW classes only - no existing class is modified.
 */
class ExtensibilityTest {

    /** A new payment method (the viva "live challenge"). */
    static class JazzCashPayment implements PaymentStrategy {
        @Override
        public PaymentResult pay(Map<String, Object> order, double amount) {
            String account = (String) order.getOrDefault("jazzCashNumber", "");
            if (account.length() == 11 && account.startsWith("03")) {
                System.out.println("JazzCash payment of PKR " + amount + " from " + account);
                return PaymentResult.paid();
            }
            System.out.println("JazzCash failed: Invalid account.");
            return PaymentResult.failed();
        }
    }

    /** A new notification channel. */
    static class WhatsAppNotification implements NotificationService {
        @Override
        public void send(Map<String, Object> order, String email, double amount) {
            System.out.println("[WHATSAPP DISPATCHED] Order confirmed! PKR "
                    + String.format("%.2f", amount));
        }
    }

    /** In-memory repository: shows persistence is swappable. */
    static class InMemoryRepository implements OrderRepository {
        final List<String> saved = new ArrayList<>();

        @Override
        public void save(String email, double payableAmount, String status) {
            saved.add(email + "|" + status);
        }
    }

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private PrintStream originalOut;
    private InMemoryRepository repository;
    private OrderBillingEngine engine;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        System.setOut(new PrintStream(out));

        PaymentRegistry payments = PaymentRegistry.withDefaults();
        payments.register("JAZZCASH", new JazzCashPayment());
        NotificationRegistry notifications = NotificationRegistry.withDefaults();
        notifications.register("WHATSAPP", new WhatsAppNotification());

        repository = new InMemoryRepository();
        engine = new OrderBillingEngine(new OrderValidator(), new DiscountCalculator(),
                new TaxCalculator(), payments, notifications, repository);
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private Map<String, Object> order(String payment) {
        Map<String, Object> order = new HashMap<>();
        order.put("customerEmail", "ali@uet.edu.pk");
        order.put("paymentMethod", payment);
        order.put("jazzCashNumber", "03211234567");
        Map<String, Object> item = new HashMap<>();
        item.put("price", 1000.0);
        item.put("quantity", 1);
        List<Map<String, Object>> items = new ArrayList<>();
        items.add(item);
        order.put("items", items);
        return order;
    }

    @Test
    void jazzCashCanBeAddedWithoutChangingExistingClasses() {
        assertTrue(engine.processOrder(order("JAZZCASH")));
        assertTrue(out.toString().contains("JazzCash payment of PKR 1170.0"));
        assertTrue(repository.saved.contains("ali@uet.edu.pk|PAID"));
    }

    @Test
    void whatsAppChannelCanBeAddedWithoutChangingExistingClasses() {
        Map<String, Object> o = order("CREDIT_CARD");
        o.put("cardNumber", "1234567890123456");
        o.put("notifyChannel", "WHATSAPP");
        assertTrue(engine.processOrder(o));
        assertTrue(out.toString().contains("[WHATSAPP DISPATCHED]"));
    }

    @Test
    void failedJazzCashPaymentIsNotSaved() {
        Map<String, Object> o = order("JAZZCASH");
        o.put("jazzCashNumber", "123");
        assertFalse(engine.processOrder(o));
        assertTrue(repository.saved.isEmpty());
    }
}
