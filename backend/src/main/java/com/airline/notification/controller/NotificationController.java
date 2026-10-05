package com.airline.notification.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.notification.dto.BroadcastNotificationRequest;
import com.airline.notification.dto.NotificationDto;
import com.airline.notification.dto.SendFlightAlertRequest;
import com.airline.notification.service.NotificationService;
import com.airline.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications & Real-Time Alerts", description = "Endpoints for traveler notifications, unread counts, and flight disruption broadcasts")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user in-app notification feed")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> getMyNotifications(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "false") boolean unreadOnly) {
        if (principal == null) {
            return ResponseEntity.ok(ApiResponse.ok(Collections.emptyList()));
        }
        List<NotificationDto> list = notificationService.getUserNotifications(principal.getId(), unreadOnly);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/unread-count")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get number of unread alerts for notification badge")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = principal != null ? notificationService.getUnreadCount(principal.getId()) : 0;
        return ResponseEntity.ok(ApiResponse.ok(Map.of("unreadCount", count)));
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mark an individual notification as read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (principal != null) {
            notificationService.markAsRead(id, principal.getId());
        }
        return ResponseEntity.ok(ApiResponse.ok("Notification marked as read", null));
    }

    @PutMapping("/mark-all-read")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mark all notifications as read for current user")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @AuthenticationPrincipal UserPrincipal principal) {
        if (principal != null) {
            notificationService.markAllAsRead(principal.getId());
        }
        return ResponseEntity.ok(ApiResponse.ok("All notifications marked as read", null));
    }

    @PostMapping("/flight-alert")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'GROUND_STAFF')")
    @Operation(summary = "Broadcast a gate change, delay, or boarding call alert to all booked passengers on a flight")
    public ResponseEntity<ApiResponse<Map<String, Object>>> broadcastFlightAlert(
            @Valid @RequestBody SendFlightAlertRequest request) {
        int count = notificationService.broadcastFlightAlert(request);
        return ResponseEntity.ok(ApiResponse.ok("Flight alert dispatched", Map.of("passengersNotified", count)));
    }

    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Send targeted notification to user or booking")
    public ResponseEntity<ApiResponse<NotificationDto>> sendNotification(
            @Valid @RequestBody BroadcastNotificationRequest request) {
        NotificationDto dto = notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Notification sent", dto));
    }
}
