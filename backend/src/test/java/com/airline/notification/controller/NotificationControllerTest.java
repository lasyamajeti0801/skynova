package com.airline.notification.controller;

import com.airline.notification.dto.BroadcastNotificationRequest;
import com.airline.notification.dto.NotificationDto;
import com.airline.notification.dto.SendFlightAlertRequest;
import com.airline.notification.enums.NotificationChannel;
import com.airline.notification.enums.NotificationPriority;
import com.airline.notification.enums.NotificationType;
import com.airline.notification.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = NotificationController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    @DisplayName("POST /api/notifications/flight-alert - Broadcast flight alert to passengers")
    void testBroadcastFlightAlert() throws Exception {
        SendFlightAlertRequest request = new SendFlightAlertRequest(
                100L, NotificationType.GATE_CHANGE, NotificationChannel.IN_APP,
                NotificationPriority.URGENT, "Gate Change", "Proceed to Gate B22");

        when(notificationService.broadcastFlightAlert(any())).thenReturn(145);

        mockMvc.perform(post("/api/notifications/flight-alert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.passengersNotified").value(145));
    }

    @Test
    @DisplayName("POST /api/notifications/send - Send targeted notification")
    void testSendNotification() throws Exception {
        BroadcastNotificationRequest request = new BroadcastNotificationRequest(
                10L, 50L, 100L, NotificationType.BOARDING_CALL,
                NotificationChannel.IN_APP, NotificationPriority.HIGH,
                "Now Boarding", "Group 1 priority boarding");

        NotificationDto dto = new NotificationDto(
                1L, 10L, 50L, "SF1234", 100L, "SF101",
                NotificationType.BOARDING_CALL, NotificationChannel.IN_APP,
                NotificationPriority.HIGH, "Now Boarding", "Group 1 priority boarding",
                false, null, Instant.now());

        when(notificationService.sendNotification(any())).thenReturn(dto);

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.type").value("BOARDING_CALL"));
    }
}
