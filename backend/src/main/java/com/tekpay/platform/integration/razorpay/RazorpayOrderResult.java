package com.tekpay.platform.integration.razorpay;

public class RazorpayOrderResult {

    private final boolean success;
    private final String orderId;
    private final String status;
    private final String errorMessage;

    public RazorpayOrderResult(boolean success, String orderId, String status, String errorMessage) {
        this.success = success;
        this.orderId = orderId;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public static RazorpayOrderResult failure(String errorMessage) {
        return new RazorpayOrderResult(false, null, null, errorMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}

