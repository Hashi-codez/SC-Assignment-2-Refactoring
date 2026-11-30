package com.uet.legacy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Small demo so you can "Run Project" in NetBeans and see the engine working. */
public class Main {

    public static void main(String[] args) {
        OrderBillingEngine engine = new OrderBillingEngine();

        System.out.println("--- Order 1: VIP, credit card, email ---");
        System.out.println("Result: " + engine.processOrder(
                order("VIP", 6000.0, 1, "CREDIT_CARD", "EMAIL")));

        System.out.println("\n--- Order 2: Student, EasyPaisa, SMS ---");
        System.out.println("Result: " + engine.processOrder(
                order("STUDENT", 1000.0, 2, "EASYPAISA", "SMS")));

        System.out.println("\n--- Order 3: Regular, cash on delivery, too expensive ---");
        System.out.println("Result: " + engine.processOrder(
                order("REGULAR", 30000.0, 1, "CASH_ON_DELIVERY", "EMAIL")));

        System.out.println("\nSaved orders are in: " + engine.getLogFilePath());
    }

    private static Map<String, Object> order(String type, double price, int qty,
            String payment, String channel) {
        Map<String, Object> order = new HashMap<>();
        order.put("customerEmail", "student@uet.edu.pk");
        order.put("customerType", type);
        order.put("paymentMethod", payment);
        order.put("notifyChannel", channel);
        order.put("cardNumber", "1234567890123456");
        order.put("mobileNumber", "03001234567");
        order.put("phone", "0300-1234567");
        Map<String, Object> item = new HashMap<>();
        item.put("price", price);
        item.put("quantity", qty);
        List<Map<String, Object>> items = new ArrayList<>();
        items.add(item);
        order.put("items", items);
        return order;
    }
}
