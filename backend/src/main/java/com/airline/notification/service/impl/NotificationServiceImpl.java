package com.airline.notification.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.notification.dto.BroadcastNotificationRequest;
import com.airline.notification.dto.NotificationDto;
import com.airline.notification.dto.SendFlightAlertRequest;
import com.airline.notification.entity.Notification;
import com.airline.notification.repository.NotificationRepository;
import com.airline.notification.service.NotificationService;
import com.airline.user.entity.User;
import com.airline.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            BookingRepository bookingRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public NotificationDto sendNotification(BroadcastNotificationRequest request) {
        User user = null;
        if (request.getUserId() != null) {
            user = userRepository.findById(request.getUserId()).orElse(null);
        }

        Booking booking = null;
        if (request.getBookingId() != null) {
            booking = bookingRepository.findById(request.getBookingId()).orElse(null);
        }

        Flight flight = null;
        if (request.getFlightId() != null) {
            flight = flightRepository.findById(request.getFlightId()).orElse(null);
        }

        Notification notification = new Notification(
                user,
                booking,
                flight,
                request.getType(),
                request.getChannel(),
                request.getPriority(),
                request.getTitle().trim(),
                request.getMessage().trim()
        );

        Notification saved = notificationRepository.save(notification);

        auditService.logAction(
                "SEND_NOTIFICATION",
                "Notification",
                saved.getId().toString(),
                null,
                "Sent " + saved.getType() + " notification to " + (user != null ? user.getEmail() : "broadcast"),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public int broadcastFlightAlert(SendFlightAlertRequest request) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        // Find all bookings for this flight
        List<Booking> bookings = bookingRepository.findByFlightId(flight.getId());
        Set<Long> notifiedUserIds = new HashSet<>();
        int count = 0;

        for (Booking b : bookings) {
            User user = b.getUser();
            if (user != null && !notifiedUserIds.contains(user.getId())) {
                notifiedUserIds.add(user.getId());
                Notification n = new Notification(
                        user,
                        b,
                        flight,
                        request.getType(),
                        request.getChannel(),
                        request.getPriority(),
                        request.getTitle().trim(),
                        request.getMessage().trim()
                );
                notificationRepository.save(n);
                count++;
            }
        }

        auditService.logAction(
                "BROADCAST_FLIGHT_ALERT",
                "Flight",
                flight.getId().toString(),
                null,
                "Broadcasted " + request.getType() + " alert for flight " + flight.getFlightNumber() + " to " + count + " travelers",
                null,
                null
        );

        return count;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getUserNotifications(Long userId, boolean unreadOnly) {
        List<Notification> list = unreadOnly
                ? notificationRepository.findByUserIdAndIsReadFalseOrderBySentAtDesc(userId)
                : notificationRepository.findByUserIdOrderBySentAtDesc(userId);

        return list.stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));

        if (notification.getUser() != null && !notification.getUser().getId().equals(userId)) {
            return; // Not user's notification
        }

        notification.setRead(true);
        notification.setReadAt(Instant.now());
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadForUser(userId);
    }

    private NotificationDto toDto(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getUser() != null ? n.getUser().getId() : null,
                n.getBooking() != null ? n.getBooking().getId() : null,
                n.getBooking() != null ? n.getBooking().getPnr() : null,
                n.getFlight() != null ? n.getFlight().getId() : null,
                n.getFlight() != null ? n.getFlight().getFlightNumber() : null,
                n.getType(),
                n.getChannel(),
                n.getPriority(),
                n.getTitle(),
                n.getMessage(),
                n.isRead(),
                n.getReadAt(),
                n.getSentAt()
        );
    }
}
