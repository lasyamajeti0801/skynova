package com.airline.payment.service;

import com.airline.payment.service.impl.RefundServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.payment.repository.RefundRepository;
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
class RefundServiceEdgeCaseTest {

    @Mock
    private RefundRepository refundRepository;

    @InjectMocks
    private RefundServiceImpl refundService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(refundRepository.findByRefundReference("REF-MISSING")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> refundService.getRefundByReference("REF-MISSING"));
    }
}
