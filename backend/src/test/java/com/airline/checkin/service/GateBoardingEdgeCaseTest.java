package com.airline.checkin.service;

import com.airline.checkin.service.impl.GateBoardingServiceImpl;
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
class GateBoardingEdgeCaseTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private GateBoardingServiceImpl gateBoardingService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(flightRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> gateBoardingService.getBoardingManifest(404L));
    }
}
