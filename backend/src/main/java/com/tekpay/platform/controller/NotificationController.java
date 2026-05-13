package com.tekpay.platform.controller;

import com.tekpay.platform.dto.SendSmsDemoRequest;
import com.tekpay.platform.model.Notification;
import com.tekpay.platform.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Notification> listNotifications() {
        return notificationService.getRecentNotifications();
    }

    @PostMapping("/send-sms-demo")
    public ResponseEntity<Notification> sendSmsDemo(@RequestBody SendSmsDemoRequest request) {
        if (request.getPhoneNumber() == null || request.getPhoneNumber().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Notification notification = notificationService.sendSmsDemo(
                request.getPhoneNumber(),
                request.getMessage()
        );
        return ResponseEntity.ok(notification);
    }
}
