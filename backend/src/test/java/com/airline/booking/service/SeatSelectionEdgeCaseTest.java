package com.airline.booking.service;

import com.airline.booking.service.impl.SeatSelectionServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.repository.FlightRepository;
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
class SeatSelectionEdgeCaseTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private SeatSelectionServiceImpl seatSelectionService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(flightRepository.findById(9999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> seatSelectionService.getSeatMapForFlight(9999L));
    }
}
