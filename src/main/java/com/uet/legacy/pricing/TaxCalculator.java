package com.uet.legacy.pricing;

import java.util.Map;

/** Responsibility: work out the tax for an amount, based on country. */
public class TaxCalculator {

    private static final double DEFAULT_RATE = 0.15;
    private static final Map<String, Double> RATES_BY_COUNTRY = Map.of(
            "PK", 0.17,
            "US", 0.08,
            "UK", 0.20);

    public double calculate(String country, double netAmount) {
        return netAmount * RATES_BY_COUNTRY.getOrDefault(country, DEFAULT_RATE);
    }
}
