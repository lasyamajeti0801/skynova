package com.airline.notification.service;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.notification.dto.NotificationDto;
import com.airline.notification.dto.SendFlightAlertRequest;
import com.airline.notification.entity.Notification;
import com.airline.notification.enums.NotificationChannel;
import com.airline.notification.enums.NotificationPriority;
import com.airline.notification.enums.NotificationType;
import com.airline.notification.repository.NotificationRepository;
import com.airline.notification.service.impl.NotificationServiceImpl;
import com.airline.user.entity.User;
import com.airline.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private NotificationService notificationService;

    private User user;
    private Flight flight;
    private Booking booking;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(
                notificationRepository,
                userRepository,
                bookingRepository,
                flightRepository,
                auditService
        );

        user = new User();
        user.setId(10L);
        user.setEmail("pax@aero.com");

        flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF101");

        booking = new Booking();
        booking.setId(50L);
        booking.setPnr("SF9900");
        booking.setUser(user);
    }

    @Test
    @DisplayName("Should broadcast flight alert to all booked passengers")
    void testBroadcastFlightAlert_Success() {
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(bookingRepository.findByFlightId(100L)).thenReturn(List.of(booking));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        SendFlightAlertRequest request = new SendFlightAlertRequest(
                100L, NotificationType.GATE_CHANGE, NotificationChannel.IN_APP,
                NotificationPriority.URGENT, "Gate Change", "Moved to Gate B22");

        int count = notificationService.broadcastFlightAlert(request);

        assertEquals(1, count);
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    @DisplayName("Should mark notification as read")
    void testMarkAsRead_Success() {
        Notification notification = new Notification(
                user, booking, flight, NotificationType.BOARDING_CALL,
                NotificationChannel.IN_APP, NotificationPriority.HIGH,
                "Boarding Now", "Boarding group 1");
        notification.setId(1L);

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        notificationService.markAsRead(1L, 10L);

        assertTrue(notification.isRead());
        assertNotNull(notification.getReadAt());
        verify(notificationRepository).save(notification);
    }

    @Test
    @DisplayName("Should return accurate unread notification count")
    void testGetUnreadCount() {
        when(notificationRepository.countByUserIdAndIsReadFalse(10L)).thenReturn(3L);

        long count = notificationService.getUnreadCount(10L);

        assertEquals(3L, count);
    }
}
