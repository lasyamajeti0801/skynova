package com.airline.cargo.service;

import com.airline.cargo.service.impl.CargoLogisticsServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.cargo.repository.AirWaybillRepository;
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
class CargoLogisticsEdgeCaseTest {

    @Mock
    private AirWaybillRepository awbRepository;

    @InjectMocks
    private CargoLogisticsServiceImpl cargoLogisticsService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(awbRepository.findByAwbNumber("000-00000000")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cargoLogisticsService.getAwbByNumber("000-00000000"));
    }
}
