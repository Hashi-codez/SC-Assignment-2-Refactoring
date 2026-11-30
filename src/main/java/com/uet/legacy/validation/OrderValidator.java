package com.uet.legacy.validation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Responsibility: check that an order is well-formed.
 * Returns an error message (or empty if the order is valid) instead of printing.
 */
public class OrderValidator {

    @SuppressWarnings("unchecked")
    public Optional<String> validate(Map<String, Object> orderData) {
        if (orderData == null || orderData.isEmpty()) {
            return Optional.of("Error: Order data is empty!");
        }

        String email = (String) orderData.get("customerEmail");
        if (email == null || !email.contains("@")) {
            return Optional.of("Error: Invalid customer email!");
        }

        List<Map<String, Object>> items = (List<Map<String, Object>>) orderData.get("items");
        if (items == null || items.isEmpty()) {
            return Optional.of("Error: Cart has no items!");
        }

        for (Map<String, Object> item : items) {
            if (!item.containsKey("price") || !item.containsKey("quantity")) {
                return Optional.of("Error: Missing item price or quantity!");
            }
            double price = (double) item.get("price");
            int quantity = (int) item.get("quantity");
            if (price <= 0 || quantity <= 0) {
                return Optional.of("Error: Invalid price or quantity for item!");
            }
        }
        return Optional.empty();
    }
}
