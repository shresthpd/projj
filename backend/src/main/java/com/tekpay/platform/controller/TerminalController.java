package com.tekpay.platform.controller;

import com.tekpay.platform.dto.TerminalOrderRequest;
import com.tekpay.platform.model.Order;
import com.tekpay.platform.model.OrderStatus;
import com.tekpay.platform.model.Product;
import com.tekpay.platform.model.Terminal;
import com.tekpay.platform.service.OrderService;
import com.tekpay.platform.service.ProductService;
import com.tekpay.platform.service.TerminalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/terminals")
public class TerminalController {

    private final TerminalService terminalService;
    private final ProductService productService;
    private final OrderService orderService;

    public TerminalController(TerminalService terminalService,
                              ProductService productService,
                              OrderService orderService) {
        this.terminalService = terminalService;
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping
    public List<Terminal> listTerminals() {
        return terminalService.getActiveTerminals();
    }

    @GetMapping("/products")
    public List<Product> listProducts() {
        return productService.getAllProducts();
    }

    @PostMapping("/{terminalId}/orders")
    public ResponseEntity<Order> createOrder(@PathVariable Long terminalId,
                                             @RequestBody TerminalOrderRequest request) {
        Order order = orderService.createTerminalOrder(terminalId, request);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{terminalId}/orders/{orderId}/proceed-to-payment")
    public ResponseEntity<Order> proceedToPayment(@PathVariable Long terminalId,
                                                  @PathVariable Long orderId) {
        Order order = orderService.proceedTerminalOrderToPayment(terminalId, orderId);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/{terminalId}/orders")
    public List<Order> listTerminalOrders(@PathVariable Long terminalId,
                                          @RequestParam(name = "status", required = false) OrderStatus status) {
        return orderService.getOrdersForTerminal(terminalId, Optional.ofNullable(status));
    }
}
