package com.tekpay.platform.repository;

import com.tekpay.platform.model.Order;
import com.tekpay.platform.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByOrder(Order order);
}
