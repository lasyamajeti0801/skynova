package com.airline.baggage.service;

import com.airline.baggage.service.impl.LostLuggageServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.baggage.repository.LostLuggageClaimRepository;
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
class LostLuggageEdgeCaseTest {

    @Mock
    private LostLuggageClaimRepository claimRepository;

    @InjectMocks
    private LostLuggageServiceImpl lostLuggageService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(claimRepository.findByPirReference("PIR-404")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> lostLuggageService.getClaimByReference("PIR-404"));
    }
}
