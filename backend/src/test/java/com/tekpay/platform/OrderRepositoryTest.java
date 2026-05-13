package com.tekpay.platform;

import com.tekpay.platform.model.*;
import com.tekpay.platform.repository.OrderRepository;
import com.tekpay.platform.repository.ProductRepository;
import com.tekpay.platform.repository.TerminalRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TerminalRepository terminalRepository;

    @Test
    void canPersistOrderWithItems() {
        Terminal terminal = new Terminal();
        terminal.setName("Front Desk Terminal");
        terminal.setLocation("Showroom");
        terminal.setStatus(TerminalStatus.ACTIVE);
        terminal = terminalRepository.save(terminal);

        Product product = new Product();
        product.setName("Demo Oil Change");
        product.setPrice(new BigDecimal("49.99"));
        product.setCurrency("USD");
        product = productRepository.save(product);

        Order order = new Order();
        order.setSource(OrderSource.TERMINAL);
        order.setTerminal(terminal);
        order.setStatus(OrderStatus.CREATED);
        order.setCurrency("USD");

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(1);
        item.setUnitPrice(product.getPrice());
        item.setLineTotal(product.getPrice());

        order.addItem(item);
        order.setTotalAmount(product.getPrice());

        Order saved = orderRepository.save(order);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getItems()).hasSize(1);
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("49.99");
        assertThat(saved.getTerminal()).isNotNull();
    }
}
