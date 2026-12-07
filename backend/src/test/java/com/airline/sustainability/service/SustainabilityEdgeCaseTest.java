package com.airline.sustainability.service;

import com.airline.sustainability.service.impl.SustainabilitySafServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.sustainability.repository.FlightEmissionsCorsiaRecordRepository;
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
class SustainabilityEdgeCaseTest {

    @Mock
    private FlightEmissionsCorsiaRecordRepository emissionsRepository;

    @InjectMocks
    private SustainabilitySafServiceImpl sustainabilitySafService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(emissionsRepository.findByFlightId(606L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> sustainabilitySafService.getEmissionsRecordByFlight(606L));
    }
}
