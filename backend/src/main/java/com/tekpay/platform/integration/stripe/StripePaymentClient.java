package com.tekpay.platform.integration.stripe;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Component
public class StripePaymentClient {

    private final String secretKey;

    public StripePaymentClient(@Value("${tekpay.stripe.secret-key:}") String secretKey) {
        this.secretKey = secretKey;
    }

    @PostConstruct
    public void init() {
        if (secretKey != null && !secretKey.isEmpty()) {
            Stripe.apiKey = secretKey;
        }
    }

    public StripePaymentResult createTestCardPayment(long amountInCents, String currency, String description) {
        if (secretKey == null || secretKey.isEmpty()) {
            return StripePaymentResult.failure("Stripe secret key (tekpay.stripe.secret-key) is not configured");
        }

        Map<String, Object> params = new HashMap<>();
        params.put("amount", amountInCents);
        params.put("currency", currency.toLowerCase());
        params.put("payment_method", "pm_card_visa");
        params.put("confirm", true);
        params.put("description", description);

        try {
            PaymentIntent intent = PaymentIntent.create(params);
            String status = intent.getStatus();
            boolean succeeded = "succeeded".equalsIgnoreCase(status);

            String failureMessage = null;
            if (!succeeded && intent.getLastPaymentError() != null) {
                failureMessage = intent.getLastPaymentError().getMessage();
            }

            return new StripePaymentResult(
                    succeeded,
                    intent.getId(),
                    status,
                    failureMessage
            );
        } catch (StripeException e) {
            return StripePaymentResult.failure(e.getMessage());
        }
    }
}
