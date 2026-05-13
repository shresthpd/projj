package com.tekpay.platform.repository;

import com.tekpay.platform.model.Notification;
import com.tekpay.platform.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findTop50ByOrderByCreatedAtDesc();

    List<Notification> findByStatus(NotificationStatus status);
}
