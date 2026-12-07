package com.airline.charter.service;

import com.airline.charter.service.impl.CharterFlightServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.charter.repository.CharterQuoteRepository;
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
class CharterFlightEdgeCaseTest {

    @Mock
    private CharterQuoteRepository quoteRepository;

    @InjectMocks
    private CharterFlightServiceImpl charterFlightService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(quoteRepository.findByQuoteNumber("CQ-NONE")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> charterFlightService.getQuoteByNumber("CQ-NONE"));
    }
}
