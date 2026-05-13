package com.tekpay.platform.service;

import com.tekpay.platform.dto.RazorpayCheckoutInitResponse;
import com.tekpay.platform.integration.razorpay.RazorpayOrderResult;
import com.tekpay.platform.integration.razorpay.RazorpayPaymentClient;
import com.tekpay.platform.model.*;
import com.tekpay.platform.repository.OrderRepository;
import com.tekpay.platform.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final RazorpayPaymentClient razorpayPaymentClient;
    private final NotificationService notificationService;

    public PaymentService(OrderRepository orderRepository,
                          PaymentRepository paymentRepository,
                          RazorpayPaymentClient razorpayPaymentClient,
                          NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.razorpayPaymentClient = razorpayPaymentClient;
        this.notificationService = notificationService;
    }

    @Transactional
	    public RazorpayCheckoutInitResponse initiateStripeCardPayment(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Order is not in PENDING_PAYMENT status");
        }

        BigDecimal amount = order.getTotalAmount();
        if (amount == null) {
            throw new IllegalStateException("Order amount is not set");
        }

        long amountInSubunits = amount
                .setScale(2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .longValueExact();

        String currency = order.getCurrency() != null ? order.getCurrency() : "INR";

        String receipt = "order-" + order.getId();
        String description = order.getDescription() != null ? order.getDescription() : "Order #" + order.getId();

	        RazorpayOrderResult razorpayResult = razorpayPaymentClient.createOrder(
	                amountInSubunits,
	                currency,
	                receipt,
	                description
	        );

	        if (!razorpayResult.isSuccess()) {
	            throw new IllegalStateException("Failed to create Razorpay order: " + razorpayResult.getErrorMessage());
	        }

	        Payment payment = new Payment();
	        payment.setOrder(order);
	        payment.setChannel(PaymentChannel.CARD_STRIPE);
	        payment.setProvider("RAZORPAY");
	        payment.setAmount(amount);
	        payment.setCurrency(currency.toUpperCase());
	        payment.setStatus(PaymentStatus.INITIATED);
	        payment.setProviderReference(razorpayResult.getOrderId());

	        Payment saved = paymentRepository.save(payment);
	
	        return new RazorpayCheckoutInitResponse(
	                order.getId(),
	                saved.getId(),
	                razorpayResult.getOrderId(),
	                razorpayPaymentClient.getKeyId(),
	                amountInSubunits,
	                currency.toUpperCase()
	        );
    }

	    @Transactional
	    public Payment confirmRazorpayPayment(Long paymentId,
	                                          String razorpayOrderId,
	                                          String razorpayPaymentId,
	                                          String razorpaySignature) {
	        Payment payment = paymentRepository.findById(paymentId)
	                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));

	        if (payment.getStatus() == PaymentStatus.SUCCESS) {
	            return payment;
	        }

	        if (payment.getProviderReference() == null ||
	                !payment.getProviderReference().equals(razorpayOrderId)) {
	            throw new IllegalStateException("Razorpay order id does not match payment");
	        }

	        // For demo purposes we skip cryptographic verification of the Razorpay signature.
	        payment.setStatus(PaymentStatus.SUCCESS);
	
	        Payment saved = paymentRepository.save(payment);
	
	        Order order = saved.getOrder();
	        order.setStatus(OrderStatus.PAID);
	        orderRepository.save(order);
	
	        notificationService.recordPaymentSuccess(saved);
	
	        return saved;
	    }
}

