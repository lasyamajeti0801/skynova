package com.airline.notification.dto;

import com.airline.notification.enums.NotificationChannel;
import com.airline.notification.enums.NotificationPriority;
import com.airline.notification.enums.NotificationType;

import java.time.Instant;

public class NotificationDto {

    private Long id;
    private Long userId;
    private Long bookingId;
    private String pnr;
    private Long flightId;
    private String flightNumber;
    private NotificationType type;
    private NotificationChannel channel;
    private NotificationPriority priority;
    private String title;
    private String message;
    private boolean read;
    private Instant readAt;
    private Instant sentAt;

    public NotificationDto() {
    }

    public NotificationDto(Long id, Long userId, Long bookingId, String pnr, Long flightId,
                           String flightNumber, NotificationType type, NotificationChannel channel,
                           NotificationPriority priority, String title, String message,
                           boolean read, Instant readAt, Instant sentAt) {
        this.id = id;
        this.userId = userId;
        this.bookingId = bookingId;
        this.pnr = pnr;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.type = type;
        this.channel = channel;
        this.priority = priority;
        this.title = title;
        this.message = message;
        this.read = read;
        this.readAt = readAt;
        this.sentAt = sentAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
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

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public void setSentAt(Instant sentAt) {
        this.sentAt = sentAt;
    }
}
