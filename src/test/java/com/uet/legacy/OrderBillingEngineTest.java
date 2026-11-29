package com.uet.legacy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Safety-net (characterization) tests. They describe what the LEGACY engine
 * does today and must pass before AND after refactoring.
 */
class OrderBillingEngineTest {

    private OrderBillingEngine engine;
    private Path logFile;
    private PrintStream originalOut;
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        engine = new OrderBillingEngine();
        logFile = tempDir.resolve("audit.log");
        engine.setLogFilePath(logFile.toString());
        originalOut = System.out;
        System.setOut(new PrintStream(out));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    // ---------- helpers ----------

    private Map<String, Object> order(String type, double price, int qty, String payment) {
        Map<String, Object> order = new HashMap<>();
        order.put("customerEmail", "ali@uet.edu.pk");
        order.put("customerType", type);
        order.put("paymentMethod", payment);
        order.put("cardNumber", "1234567890123456");
        order.put("mobileNumber", "03001234567");
        order.put("items", items(1, price, qty));
        return order;
    }

    private List<Map<String, Object>> items(int count, double price, int qty) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("price", price);
            item.put("quantity", qty);
            items.add(item);
        }
        return items;
    }

    private String output() {
        return out.toString();
    }

    // ---------- 1. standard order ----------

    @Test
    void standardRegularOrderIsAccepted() {
        assertTrue(engine.processOrder(order("REGULAR", 1000.0, 1, "CREDIT_CARD")));
        assertTrue(output().contains("PKR 1170.00 is confirmed"));
    }

    @Test
    void missingCustomerTypeBehavesLikeRegular() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.remove("customerType");
        assertTrue(engine.processOrder(o));
        assertTrue(output().contains("PKR 1170.00 is confirmed"));
    }

    @Test
    void multipleItemsAndQuantitiesAreSummed() {
        Map<String, Object> o = order("REGULAR", 500.0, 2, "CREDIT_CARD");
        o.put("items", new ArrayList<>(List.of(
                new HashMap<>(Map.of("price", 500.0, "quantity", 2)),
                new HashMap<>(Map.of("price", 250.0, "quantity", 4)))));
        assertTrue(engine.processOrder(o));
        assertTrue(output().contains("PKR 2340.00 is confirmed")); // 2000 + 17% tax
    }

    // ---------- 2. discount rules ----------

    @ParameterizedTest
    @CsvSource({
        "REGULAR,1000,1170.00",
        "REGULAR,10000,11700.00",
        "REGULAR,11000,12285.00",
        "VIP,1000,1053.00",
        "VIP,5000,5265.00",
        "VIP,6000,5967.00",
        "STUDENT,1000,1076.40",
        "CORPORATE,1000,1111.50",
        "UNKNOWN,1000,1170.00"
    })
    void discountRulesProduceExpectedPayable(String type, double price, String expectedPayable) {
        assertTrue(engine.processOrder(order(type, price, 1, "CREDIT_CARD")));
        assertTrue(output().contains("PKR " + expectedPayable + " is confirmed"));
    }

    @Test
    void corporateWithTenLineItemsGetsBulkDiscount() {
        Map<String, Object> o = order("CORPORATE", 100.0, 1, "CREDIT_CARD");
        o.put("items", items(10, 100.0, 1)); // 1000 total, 20% off, +17% tax
        assertTrue(engine.processOrder(o));
        assertTrue(output().contains("PKR 936.00 is confirmed"));
    }

    @Test
    void corporateWithNineLineItemsGetsStandardDiscount() {
        Map<String, Object> o = order("CORPORATE", 100.0, 1, "CREDIT_CARD");
        o.put("items", items(9, 100.0, 1)); // 900 total, 5% off, +17% tax
        assertTrue(engine.processOrder(o));
        assertTrue(output().contains("PKR 1000.35 is confirmed"));
    }

    // ---------- 3. tax by country ----------

    @ParameterizedTest
    @CsvSource({"PK,1170.00", "US,1080.00", "UK,1200.00", "FR,1150.00"})
    void taxDependsOnCountry(String country, String expectedPayable) {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("country", country);
        assertTrue(engine.processOrder(o));
        assertTrue(output().contains("PKR " + expectedPayable + " is confirmed"));
    }

    // ---------- 4. payment options ----------

    @Test
    void missingPaymentMethodDefaultsToCashAndFails() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.remove("paymentMethod");
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("Unsupported payment method: CASH"));
    }

    @Test
    void unsupportedPaymentMethodFails() {
        assertFalse(engine.processOrder(order("REGULAR", 1000.0, 1, "BITCOIN")));
        assertTrue(output().contains("Unsupported payment method: BITCOIN"));
    }

    @Test
    void validCreditCardSucceeds() {
        assertTrue(engine.processOrder(order("REGULAR", 1000.0, 1, "CREDIT_CARD")));
        assertTrue(output().contains("Processing credit card payment of PKR 1170.0"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1234", "12345678901234567", "123456789012345a"})
    void invalidCreditCardFails(String card) {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("cardNumber", card);
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("Card declined: Must be 16 digits."));
    }

    @Test
    void validEasyPaisaSucceeds() {
        assertTrue(engine.processOrder(order("REGULAR", 1000.0, 1, "EASYPAISA")));
        assertTrue(output().contains("Sending EasyPaisa OTP push to 03001234567 for PKR 1170.0"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "04001234567", "0300123", "030012345678"})
    void invalidEasyPaisaFails(String mobile) {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "EASYPAISA");
        o.put("mobileNumber", mobile);
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("EasyPaisa failed: Invalid mobile number."));
    }

    @Test
    void cashOnDeliveryUnderLimitSucceeds() {
        assertTrue(engine.processOrder(order("REGULAR", 1000.0, 1, "CASH_ON_DELIVERY")));
    }

    @Test
    void cashOnDeliveryAboveLimitFails() {
        assertFalse(engine.processOrder(order("REGULAR", 22000.0, 1, "CASH_ON_DELIVERY")));
        assertTrue(output().contains("Cash on delivery not allowed for orders above PKR 25,000."));
    }

    // ---------- 5. invalid input / error paths ----------

    @Test
    void nullOrderIsRejected() {
        assertFalse(engine.processOrder(null));
        assertTrue(output().contains("Error: Order data is empty!"));
    }

    @Test
    void emptyOrderIsRejected() {
        assertFalse(engine.processOrder(new HashMap<>()));
        assertTrue(output().contains("Error: Order data is empty!"));
    }

    @Test
    void missingEmailIsRejected() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.remove("customerEmail");
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("Error: Invalid customer email!"));
    }

    @Test
    void invalidEmailWithoutAtIsRejected() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("customerEmail", "ali.uet.edu.pk");
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("Error: Invalid customer email!"));
    }

    @Test
    void missingItemsListIsRejected() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.remove("items");
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("Error: Cart has no items!"));
    }

    @Test
    void emptyItemsListIsRejected() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("items", new ArrayList<>());
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("Error: Cart has no items!"));
    }

    @Test
    void itemMissingPriceIsRejected() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("items", List.of(new HashMap<>(Map.of("quantity", 1))));
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("Error: Missing item price or quantity!"));
    }

    @Test
    void itemMissingQuantityIsRejected() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("items", List.of(new HashMap<>(Map.of("price", 1000.0))));
        assertFalse(engine.processOrder(o));
        assertTrue(output().contains("Error: Missing item price or quantity!"));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -50.0})
    void nonPositivePriceIsRejected(double badPrice) {
        assertFalse(engine.processOrder(order("REGULAR", badPrice, 1, "CREDIT_CARD")));
        assertTrue(output().contains("Error: Invalid price or quantity for item!"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -2})
    void nonPositiveQuantityIsRejected(int badQty) {
        assertFalse(engine.processOrder(order("REGULAR", 1000.0, badQty, "CREDIT_CARD")));
        assertTrue(output().contains("Error: Invalid price or quantity for item!"));
    }

    @Test
    void integerPriceThrowsClassCastException() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("items", List.of(new HashMap<>(Map.of("price", 1000, "quantity", 1))));
        assertThrows(ClassCastException.class, () -> engine.processOrder(o));
    }

    // ---------- 6. audit log ----------

    @Test
    void successfulOrderWritesAuditLog() throws IOException {
        assertTrue(engine.processOrder(order("REGULAR", 1000.0, 1, "CREDIT_CARD")));
        String log = Files.readString(logFile);
        assertTrue(log.contains("Order for: ali@uet.edu.pk"));
        assertTrue(log.contains("Payable: PKR 1170.0"));
        assertTrue(log.contains("Status: PAID"));
    }

    @Test
    void cashOnDeliveryWritesPendingCashStatusToLog() throws IOException {
        assertTrue(engine.processOrder(order("REGULAR", 1000.0, 1, "CASH_ON_DELIVERY")));
        String log = Files.readString(logFile);
        assertTrue(log.contains("Status: PENDING_CASH"));
    }

    @Test
    void failedOrderDoesNotWriteAuditLog() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("cardNumber", "bad");
        assertFalse(engine.processOrder(o));
        assertTrue(Files.notExists(logFile));
    }

    // ---------- 7. notifications ----------

    @Test
    void smsNotificationUsesProvidedPhone() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("notifyChannel", "SMS");
        o.put("phone", "0300-9876543");
        assertTrue(engine.processOrder(o));
        assertTrue(output().contains("[SMS DISPATCHED] To: 0300-9876543 | Order confirmed! Paid: PKR 1170.00"));
    }

    @Test
    void smsNotificationUsesDefaultPhoneWhenMissing() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("notifyChannel", "SMS");
        assertTrue(engine.processOrder(o));
        assertTrue(output().contains("[SMS DISPATCHED] To: 0300-0000000 | Order confirmed! Paid: PKR 1170.00"));
    }

    @Test
    void unknownNotificationChannelStillSucceeds() {
        Map<String, Object> o = order("REGULAR", 1000.0, 1, "CREDIT_CARD");
        o.put("notifyChannel", "PUSH");
        assertTrue(engine.processOrder(o));
        assertFalse(output().contains("DISPATCHED"));
    }
}
