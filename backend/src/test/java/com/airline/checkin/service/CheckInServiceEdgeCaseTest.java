package com.airline.checkin.service;

import com.airline.checkin.service.impl.CheckInServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.checkin.repository.BoardingPassRepository;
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
class CheckInServiceEdgeCaseTest {

    @Mock
    private BoardingPassRepository boardingPassRepository;

    @InjectMocks
    private CheckInServiceImpl checkInService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(boardingPassRepository.findByBoardingPassNumber("BP-404")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> checkInService.getBoardingPassByNumber("BP-404"));
    }
}
