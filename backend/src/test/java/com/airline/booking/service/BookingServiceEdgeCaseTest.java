package com.airline.booking.service;

import com.airline.booking.service.impl.BookingServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.booking.repository.BookingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceEdgeCaseTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(bookingRepository.findByPnr("NOPE99")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookingService.getBookingByPnr("NOPE99"));
    }
}
