package com.airline.maintenance.service;

import com.airline.maintenance.service.impl.AircraftMaintenanceServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.maintenance.repository.AircraftMaintenanceLogRepository;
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
class MaintenanceEdgeCaseTest {

    @Mock
    private AircraftMaintenanceLogRepository logRepository;

    @InjectMocks
    private AircraftMaintenanceServiceImpl aircraftMaintenanceService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(logRepository.findByLogNumber("MRO-404")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> aircraftMaintenanceService.getLogByNumber("MRO-404"));
    }
}
