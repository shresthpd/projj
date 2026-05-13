package com.tekpay.platform;

import com.tekpay.platform.controller.ServiceOrderController;
import com.tekpay.platform.model.Order;
import com.tekpay.platform.model.OrderSource;
import com.tekpay.platform.model.OrderStatus;
import com.tekpay.platform.service.OrderService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ServiceOrderController.class)
class ServiceOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Test
    void listServiceOrdersReturnsPendingOrders() throws Exception {
        Order order = new Order();
        order.setId(100L);
        order.setSource(OrderSource.SERVICE);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(new BigDecimal("49.99"));
        order.setCurrency("USD");

        Mockito.when(orderService.listServiceOrders(OrderStatus.PENDING_PAYMENT))
                .thenReturn(Collections.singletonList(order));

        mockMvc.perform(get("/api/service/orders").param("status", "PENDING_PAYMENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100));
    }
}
