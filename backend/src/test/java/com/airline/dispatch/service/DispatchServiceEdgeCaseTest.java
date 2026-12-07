package com.airline.dispatch.service;

import com.airline.dispatch.service.impl.DispatchServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.dispatch.repository.OperationalFlightPlanRepository;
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
class DispatchServiceEdgeCaseTest {

    @Mock
    private OperationalFlightPlanRepository ofpRepository;

    @InjectMocks
    private DispatchServiceImpl dispatchService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(ofpRepository.findByFlightId(707L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> dispatchService.getOfpByFlight(707L));
    }
}
