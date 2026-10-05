package com.airline.notification.service;

import com.airline.notification.dto.BroadcastNotificationRequest;
import com.airline.notification.dto.NotificationDto;
import com.airline.notification.dto.SendFlightAlertRequest;

import java.util.List;

public interface NotificationService {

    NotificationDto sendNotification(BroadcastNotificationRequest request);

    int broadcastFlightAlert(SendFlightAlertRequest request);

    List<NotificationDto> getUserNotifications(Long userId, boolean unreadOnly);

    long getUnreadCount(Long userId);

    void markAsRead(Long notificationId, Long userId);

    void markAllAsRead(Long userId);
}
