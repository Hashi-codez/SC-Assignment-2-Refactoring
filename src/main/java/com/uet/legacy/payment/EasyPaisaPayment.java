package com.uet.legacy.payment;

import java.util.Map;

public class EasyPaisaPayment implements PaymentStrategy {

    private static final int MOBILE_LENGTH = 11;
    private static final String MOBILE_PREFIX = "03";

    @Override
    public PaymentResult pay(Map<String, Object> order, double amount) {
        String mobileNo = (String) order.getOrDefault("mobileNumber", "");
        if (mobileNo.length() == MOBILE_LENGTH && mobileNo.startsWith(MOBILE_PREFIX)) {
            System.out.println("Sending EasyPaisa OTP push to " + mobileNo + " for PKR " + amount);
            return PaymentResult.paid();
        }
        System.out.println("EasyPaisa failed: Invalid mobile number.");
        return PaymentResult.failed();
    }
}
