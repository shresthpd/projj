package com.tekpay.platform.integration.razorpay;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Component
public class RazorpayPaymentClient {

    private static final Logger log = LoggerFactory.getLogger(RazorpayPaymentClient.class);

    private static final String RAZORPAY_ORDERS_URL = "https://api.razorpay.com/v1/orders";

    private final String keyId;
    private final String keySecret;
    private final RestTemplate restTemplate;

    public RazorpayPaymentClient(@Value("${tekpay.razorpay.key-id:}") String keyId,
                                 @Value("${tekpay.razorpay.key-secret:}") String keySecret) {
        // Trim to avoid subtle issues with accidental whitespace in properties
        this.keyId = keyId != null ? keyId.trim() : null;
        this.keySecret = keySecret != null ? keySecret.trim() : null;
        this.restTemplate = new RestTemplate();
    }

	    public String getKeyId() {
	        return keyId;
	    }

    public RazorpayOrderResult createOrder(long amountInSubunits, String currency, String receipt, String description) {
        if (keyId == null || keyId.isEmpty() || keySecret == null || keySecret.isEmpty()) {
            return RazorpayOrderResult.failure("Razorpay keys (tekpay.razorpay.key-id / tekpay.razorpay.key-secret) are not configured");
        }

        Map<String, Object> body = new HashMap<>();
        body.put("amount", amountInSubunits);
        body.put("currency", currency.toUpperCase());
        body.put("receipt", receipt);

        Map<String, Object> notes = new HashMap<>();
        notes.put("description", description);
        body.put("notes", notes);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, buildBasicAuthHeader());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(RAZORPAY_ORDERS_URL, entity, Map.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                log.warn("Non-success response from Razorpay orders API: status={}, body={}",
                        response.getStatusCode(), response.getBody());
                return RazorpayOrderResult.failure("Razorpay order creation failed with status: " + response.getStatusCode());
            }

            Map<?, ?> responseBody = response.getBody();
            Object idObj = responseBody.get("id");
            Object statusObj = responseBody.get("status");

            String orderId = idObj != null ? idObj.toString() : null;
            String status = statusObj != null ? statusObj.toString() : null;

            if (orderId == null) {
                return RazorpayOrderResult.failure("Razorpay order id missing in response");
            }

            return new RazorpayOrderResult(true, orderId, status, null);
        } catch (Exception e) {
            log.error("Error while calling Razorpay orders API", e);
            return RazorpayOrderResult.failure(e.getMessage());
        }
    }

    private String buildBasicAuthHeader() {
        String creds = keyId + ":" + keySecret;
        String encoded = Base64.getEncoder().encodeToString(creds.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }
}

