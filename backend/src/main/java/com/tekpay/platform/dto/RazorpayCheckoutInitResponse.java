package com.tekpay.platform.dto;

public class RazorpayCheckoutInitResponse {

    private Long orderId;
    private Long paymentId;
    private String razorpayOrderId;
    private String razorpayKeyId;
    private Long amount;
    private String currency;

    public RazorpayCheckoutInitResponse() {
    }

    public RazorpayCheckoutInitResponse(Long orderId,
                                        Long paymentId,
                                        String razorpayOrderId,
                                        String razorpayKeyId,
                                        Long amount,
                                        String currency) {
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.razorpayOrderId = razorpayOrderId;
        this.razorpayKeyId = razorpayKeyId;
        this.amount = amount;
        this.currency = currency;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public String getRazorpayKeyId() {
        return razorpayKeyId;
    }

    public void setRazorpayKeyId(String razorpayKeyId) {
        this.razorpayKeyId = razorpayKeyId;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
