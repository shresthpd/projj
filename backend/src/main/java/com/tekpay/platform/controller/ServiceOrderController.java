package com.tekpay.platform.controller;

import com.tekpay.platform.model.Order;
import com.tekpay.platform.model.OrderStatus;
import com.tekpay.platform.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service/orders")
public class ServiceOrderController {

    private final OrderService orderService;

    public ServiceOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<Order> listServiceOrders(@RequestParam(name = "status", defaultValue = "PENDING_PAYMENT") OrderStatus status) {
        return orderService.listServiceOrders(status);
    }

    @GetMapping("/{orderId}")
    public Order getServiceOrder(@PathVariable Long orderId) {
        return orderService.getServiceOrder(orderId);
    }
}
