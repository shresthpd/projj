package com.tekpay.platform.integration.stripe;

public class StripePaymentResult {

    private final boolean success;
    private final String paymentIntentId;
    private final String status;
    private final String errorMessage;

    public StripePaymentResult(boolean success, String paymentIntentId, String status, String errorMessage) {
        this.success = success;
        this.paymentIntentId = paymentIntentId;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public static StripePaymentResult failure(String errorMessage) {
        return new StripePaymentResult(false, null, null, errorMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getPaymentIntentId() {
        return paymentIntentId;
    }

    public String getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
