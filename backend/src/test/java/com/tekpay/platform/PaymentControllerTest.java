package com.tekpay.platform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tekpay.platform.controller.PaymentController;
import com.tekpay.platform.dto.RazorpayCheckoutInitResponse;
import com.tekpay.platform.dto.StripePaymentRequest;
import com.tekpay.platform.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void initiateStripePaymentReturnsRazorpayCheckoutInitResponse() throws Exception {
        RazorpayCheckoutInitResponse initResponse = new RazorpayCheckoutInitResponse(
                1L,              // orderId
                10L,             // paymentId
                "order_123",    // razorpayOrderId
                "rzp_test_key", // razorpayKeyId
                4999L,           // amount in subunits
                "USD"           // currency
        );

        Mockito.when(paymentService.initiateStripeCardPayment(1L))
                .thenReturn(initResponse);

        StripePaymentRequest request = new StripePaymentRequest();
        request.setOrderId(1L);

        mockMvc.perform(post("/api/payments/card/stripe/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.paymentId").value(10))
                .andExpect(jsonPath("$.razorpayOrderId").value("order_123"))
                .andExpect(jsonPath("$.razorpayKeyId").value("rzp_test_key"))
                .andExpect(jsonPath("$.amount").value(4999))
                .andExpect(jsonPath("$.currency").value("USD"));
    }
}
