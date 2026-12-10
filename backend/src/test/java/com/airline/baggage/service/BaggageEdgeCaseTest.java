package com.airline.baggage.service;

import com.airline.baggage.service.impl.BaggageHandlingServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.baggage.repository.BaggageItemRepository;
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
class BaggageEdgeCaseTest {

    @Mock
    private BaggageItemRepository baggageRepository;

    @InjectMocks
    private BaggageHandlingServiceImpl baggageHandlingService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(baggageRepository.findByTagNumber("TAG-404")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> baggageHandlingService.trackBaggageByTag("TAG-404"));
    }
}
