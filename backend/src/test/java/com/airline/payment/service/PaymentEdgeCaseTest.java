package com.airline.payment.service;

import com.airline.payment.service.impl.PaymentProcessingServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.payment.repository.PaymentRepository;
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
class PaymentEdgeCaseTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentProcessingServiceImpl paymentProcessingService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(paymentRepository.findByPaymentReference("PAY-MISSING")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> paymentProcessingService.getPaymentByReference("PAY-MISSING"));
    }
}
