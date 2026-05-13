package com.tekpay.platform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tekpay.platform.controller.NotificationController;
import com.tekpay.platform.dto.SendSmsDemoRequest;
import com.tekpay.platform.model.Notification;
import com.tekpay.platform.model.NotificationChannel;
import com.tekpay.platform.model.NotificationStatus;
import com.tekpay.platform.model.NotificationType;
import com.tekpay.platform.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listNotificationsReturnsLatest() throws Exception {
        Notification notification = new Notification();
        notification.setId(1L);
        notification.setType(NotificationType.ORDER_EVENT);
        notification.setChannel(NotificationChannel.IN_APP);
        notification.setStatus(NotificationStatus.CREATED);
        notification.setTitle("Order created");
        notification.setMessage("Order #1 created");
        notification.setCreatedAt(LocalDateTime.now());

        Mockito.when(notificationService.getRecentNotifications())
                .thenReturn(Collections.singletonList(notification));

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Order created"));
    }

    @Test
    void sendSmsDemoRequiresPhoneNumber() throws Exception {
        SendSmsDemoRequest request = new SendSmsDemoRequest();
        request.setMessage("Hello");

        mockMvc.perform(post("/api/notifications/send-sms-demo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
