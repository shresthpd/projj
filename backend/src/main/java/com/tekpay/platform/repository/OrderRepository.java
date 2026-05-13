package com.tekpay.platform.repository;

import com.tekpay.platform.model.Order;
import com.tekpay.platform.model.OrderSource;
import com.tekpay.platform.model.OrderStatus;
import com.tekpay.platform.model.Terminal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findBySourceAndStatus(OrderSource source, OrderStatus status);

    List<Order> findByTerminalAndStatus(Terminal terminal, OrderStatus status);
}
