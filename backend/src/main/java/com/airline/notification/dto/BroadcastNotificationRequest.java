package com.airline.notification.dto;

import com.airline.notification.enums.NotificationChannel;
import com.airline.notification.enums.NotificationPriority;
import com.airline.notification.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BroadcastNotificationRequest {

    private Long userId;
    private Long bookingId;
    private Long flightId;

    @NotNull(message = "Notification type is required")
    private NotificationType type;

    private NotificationChannel channel = NotificationChannel.IN_APP;
    private NotificationPriority priority = NotificationPriority.NORMAL;

    @NotBlank(message = "Notification title is required")
    private String title;

    @NotBlank(message = "Notification message is required")
    private String message;

    public BroadcastNotificationRequest() {
    }

    public BroadcastNotificationRequest(Long userId, Long bookingId, Long flightId,
                                       NotificationType type, NotificationChannel channel,
                                       NotificationPriority priority, String title, String message) {
        this.userId = userId;
        this.bookingId = bookingId;
        this.flightId = flightId;
        this.type = type;
        this.channel = channel != null ? channel : NotificationChannel.IN_APP;
        this.priority = priority != null ? priority : NotificationPriority.NORMAL;
        this.title = title;
        this.message = message;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public NotificationPriority getPriority() {
        return priority;
    }

    public void setPriority(NotificationPriority priority) {
        this.priority = priority;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
