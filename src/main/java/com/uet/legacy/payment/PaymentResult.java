package com.uet.legacy.payment;

/** Outcome of one payment attempt: did it work, and what status goes in the log. */
public final class PaymentResult {

    private final boolean success;
    private final String status;

    private PaymentResult(boolean success, String status) {
        this.success = success;
        this.status = status;
    }

    public static PaymentResult paid()    { return new PaymentResult(true, "PAID"); }
    public static PaymentResult pending() { return new PaymentResult(true, "PENDING_CASH"); }
    public static PaymentResult failed()  { return new PaymentResult(false, "FAILED"); }

    public boolean isSuccess() { return success; }
    public String getStatus()  { return status; }
}
