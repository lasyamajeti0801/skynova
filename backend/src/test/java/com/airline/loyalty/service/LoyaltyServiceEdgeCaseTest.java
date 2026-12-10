package com.airline.loyalty.service;

import com.airline.loyalty.service.impl.LoyaltyServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.loyalty.repository.LoyaltyAccountRepository;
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
class LoyaltyServiceEdgeCaseTest {

    @Mock
    private LoyaltyAccountRepository accountRepository;

    @InjectMocks
    private LoyaltyServiceImpl loyaltyService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(accountRepository.findByAccountNumber("SN-NONE")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loyaltyService.getAccountByNumber("SN-NONE"));
    }
}
