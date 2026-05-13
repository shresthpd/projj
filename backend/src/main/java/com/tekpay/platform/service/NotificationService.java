package com.tekpay.platform.service;

import com.tekpay.platform.model.*;
import com.tekpay.platform.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<Notification> getRecentNotifications() {
        return notificationRepository.findTop50ByOrderByCreatedAtDesc();
    }

    @Transactional
    public Notification recordOrderCreated(Order order) {
        Notification notification = new Notification();
        notification.setType(NotificationType.ORDER_EVENT);
        notification.setChannel(NotificationChannel.IN_APP);
        notification.setStatus(NotificationStatus.CREATED);
        notification.setOrder(order);
        notification.setTitle("Order created");
        notification.setMessage("Order #" + order.getId() + " created with total "
                + order.getTotalAmount() + " " + order.getCurrency());
        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification recordPaymentSuccess(Payment payment) {
        Notification notification = new Notification();
        notification.setType(NotificationType.PAYMENT_EVENT);
        notification.setChannel(NotificationChannel.IN_APP);
        notification.setStatus(NotificationStatus.CREATED);
        notification.setOrder(payment.getOrder());
        notification.setPayment(payment);
        notification.setTitle("Payment successful");
        notification.setMessage("Payment #" + payment.getId() + " for order #"
                + payment.getOrder().getId() + " succeeded via " + payment.getChannel());
        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification sendSmsDemo(String phoneNumber, String message) {
        String body = (message == null || message.isBlank())
                ? "Demo SMS from TekPay Platform"
                : message;

        log.info("SIMULATED SMS to {}: {}", phoneNumber, body);

        Notification notification = new Notification();
        notification.setType(NotificationType.PAYMENT_EVENT);
        notification.setChannel(NotificationChannel.SMS_SIMULATED);
        notification.setStatus(NotificationStatus.SENT);
        notification.setTitle("SMS sent to " + phoneNumber);
        notification.setMessage(body);

        return notificationRepository.save(notification);
    }
}
