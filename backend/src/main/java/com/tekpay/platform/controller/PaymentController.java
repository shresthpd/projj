package com.tekpay.platform.controller;

import com.tekpay.platform.dto.RazorpayCheckoutInitResponse;
import com.tekpay.platform.dto.RazorpayPaymentConfirmationRequest;
import com.tekpay.platform.dto.StripePaymentRequest;
import com.tekpay.platform.model.Payment;
import com.tekpay.platform.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

	    @PostMapping("/card/stripe/initiate")
	    public ResponseEntity<RazorpayCheckoutInitResponse> initiateStripePayment(@RequestBody StripePaymentRequest request) {
	        if (request.getOrderId() == null) {
	            return ResponseEntity.badRequest().build();
	        }
	        RazorpayCheckoutInitResponse response = paymentService.initiateStripeCardPayment(request.getOrderId());
	        return ResponseEntity.ok(response);
	    }

	    @PostMapping("/razorpay/confirm")
	    public ResponseEntity<Payment> confirmRazorpayPayment(@RequestBody RazorpayPaymentConfirmationRequest request) {
	        if (request.getPaymentId() == null || request.getRazorpayOrderId() == null) {
	            return ResponseEntity.badRequest().build();
	        }
	        Payment payment = paymentService.confirmRazorpayPayment(
	                request.getPaymentId(),
	                request.getRazorpayOrderId(),
	                request.getRazorpayPaymentId(),
	                request.getRazorpaySignature()
	        );
	        return ResponseEntity.ok(payment);
	    }
}
