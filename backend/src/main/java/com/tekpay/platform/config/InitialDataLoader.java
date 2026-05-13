package com.tekpay.platform.config;

import com.tekpay.platform.model.*;
import com.tekpay.platform.repository.OrderRepository;
import com.tekpay.platform.repository.ProductRepository;
import com.tekpay.platform.repository.TerminalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

@Component
public class InitialDataLoader implements CommandLineRunner {

    private final TerminalRepository terminalRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public InitialDataLoader(TerminalRepository terminalRepository,
                             ProductRepository productRepository,
                             OrderRepository orderRepository) {
        this.terminalRepository = terminalRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) {
        if (terminalRepository.count() == 0) {
            seedTerminals();
        }
        if (productRepository.count() == 0) {
            seedProducts();
        }
        if (orderRepository.count() == 0) {
            seedServiceOrders();
        }
    }

    private void seedTerminals() {
        Terminal t1 = new Terminal();
        t1.setName("Front Desk Terminal 1");
        t1.setLocation("Showroom Front Desk");
        t1.setStatus(TerminalStatus.ACTIVE);

        Terminal t2 = new Terminal();
        t2.setName("Service Bay Terminal 1");
        t2.setLocation("Service Bay");
        t2.setStatus(TerminalStatus.ACTIVE);

        terminalRepository.saveAll(Arrays.asList(t1, t2));
    }

    private void seedProducts() {
        Product oilChange = new Product();
        oilChange.setName("Oil Change");
        oilChange.setPrice(new BigDecimal("49.99"));
        oilChange.setCurrency("USD");

        Product tireRotation = new Product();
        tireRotation.setName("Tire Rotation");
        tireRotation.setPrice(new BigDecimal("39.99"));
        tireRotation.setCurrency("USD");

        Product brakePads = new Product();
        brakePads.setName("Brake Pads Set");
        brakePads.setPrice(new BigDecimal("129.99"));
        brakePads.setCurrency("USD");

        productRepository.saveAll(Arrays.asList(oilChange, tireRotation, brakePads));
    }

    private void seedServiceOrders() {
        if (productRepository.count() == 0) {
            return;
        }

        Product oilChange = productRepository.findAll().get(0);

        Order serviceOrder = new Order();
        serviceOrder.setSource(OrderSource.SERVICE);
        serviceOrder.setDescription("Service Invoice #S-101 - Oil Change");
        serviceOrder.setStatus(OrderStatus.PENDING_PAYMENT);
        serviceOrder.setCurrency("USD");

        OrderItem item = new OrderItem();
        item.setProduct(oilChange);
        item.setQuantity(1);
        item.setUnitPrice(oilChange.getPrice());
        item.setLineTotal(oilChange.getPrice());

        serviceOrder.addItem(item);
        serviceOrder.setTotalAmount(oilChange.getPrice());

        orderRepository.saveAll(Collections.singletonList(serviceOrder));
    }
}
