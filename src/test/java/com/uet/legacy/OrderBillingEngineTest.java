package com.uet.legacy;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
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
}
