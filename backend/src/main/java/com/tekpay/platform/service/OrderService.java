package com.tekpay.platform.service;

import com.tekpay.platform.dto.TerminalOrderItemRequest;
import com.tekpay.platform.dto.TerminalOrderRequest;
import com.tekpay.platform.model.*;
import com.tekpay.platform.repository.OrderRepository;
import com.tekpay.platform.repository.ProductRepository;
import com.tekpay.platform.repository.TerminalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final TerminalRepository terminalRepository;
	    private final NotificationService notificationService;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
	                        TerminalRepository terminalRepository,
	                        NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.terminalRepository = terminalRepository;
	        this.notificationService = notificationService;
    }

    @Transactional
    public Order createTerminalOrder(Long terminalId, TerminalOrderRequest request) {
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        Order order = new Order();
        order.setSource(OrderSource.TERMINAL);
        order.setTerminal(terminal);
        order.setStatus(OrderStatus.CREATED);
        order.setCurrency("USD");

        BigDecimal total = BigDecimal.ZERO;

        for (TerminalOrderItemRequest itemRequest : request.getItems()) {
            Long productId = itemRequest.getProductId();
            int quantity = itemRequest.getQuantity();

            if (productId == null || quantity <= 0) {
                continue;
            }

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitPrice(product.getPrice());
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            item.setLineTotal(lineTotal);

            order.addItem(item);
            total = total.add(lineTotal);
        }

        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain valid items");
        }

        order.setTotalAmount(total);
	        Order saved = orderRepository.save(order);
	        notificationService.recordOrderCreated(saved);
	        return saved;
    }

    @Transactional
    public Order proceedTerminalOrderToPayment(Long terminalId, Long orderId) {
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        if (!terminal.equals(order.getTerminal())) {
            throw new IllegalArgumentException("Order does not belong to terminal");
        }

        if (order.getStatus() != OrderStatus.CREATED) {
            return order;
        }

        order.setStatus(OrderStatus.PENDING_PAYMENT);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersForTerminal(Long terminalId, Optional<OrderStatus> status) {
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));

        if (status.isPresent()) {
            return orderRepository.findByTerminalAndStatus(terminal, status.get());
        }
        return orderRepository.findByTerminalAndStatus(terminal, OrderStatus.CREATED);
    }

    @Transactional(readOnly = true)
    public List<Order> listServiceOrders(OrderStatus status) {
        return orderRepository.findBySourceAndStatus(OrderSource.SERVICE, status);
    }

    @Transactional(readOnly = true)
    public Order getServiceOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.getSource() != OrderSource.SERVICE) {
            throw new IllegalArgumentException("Order is not a service order");
        }
        return order;
    }
}
