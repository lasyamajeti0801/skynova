package com.airline.payment.service;

import com.airline.payment.service.impl.InvoiceServiceImpl;
import com.airline.exception.ResourceNotFoundException;
import com.airline.payment.repository.InvoiceRepository;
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
class InvoiceServiceEdgeCaseTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @InjectMocks
    private InvoiceServiceImpl invoiceService;

    @Test
    @DisplayName("Should throw ResourceNotFoundException when record does not exist")
    void testMissingEntityThrowsNotFound() {
        when(invoiceRepository.findByInvoiceNumber("INV-404")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> invoiceService.getInvoiceByNumber("INV-404"));
    }
}
