package com.airline.payment.controller;

import com.airline.payment.dto.PaymentDto;
import com.airline.payment.dto.ProcessPaymentRequest;
import com.airline.payment.enums.PaymentMethod;
import com.airline.payment.enums.PaymentStatus;
import com.airline.payment.service.PaymentProcessingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = PaymentController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PaymentProcessingService paymentService;

    @Test
    @DisplayName("POST /api/payments/process - Process payment intent")
    void testProcessPayment() throws Exception {
        ProcessPaymentRequest request = new ProcessPaymentRequest(
                10L, PaymentMethod.CREDIT_CARD, "IDEMP-TEST-1", null, "123 Street", null,
                "4111222233334444", "12/28", "123", "Jane Doe"
        );

        PaymentDto response = new PaymentDto(
                1L, 10L, "SF1010", "ref-payment-123", PaymentMethod.CREDIT_CARD,
                PaymentStatus.COMPLETED, new BigDecimal("550.00"), "USD", "TXN-123",
                Instant.now(), "INV-2026-00001"
        );

        when(paymentService.processPayment(any())).thenReturn(response);

        mockMvc.perform(post("/api/payments/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.paymentStatus").value("COMPLETED"))
                .andExpect(jsonPath("$.data.invoiceNumber").value("INV-2026-00001"));
    }

    @Test
    @DisplayName("GET /api/payments/{paymentReference} - Fetch payment by reference")
    void testGetPaymentByReference() throws Exception {
        PaymentDto response = new PaymentDto(
                1L, 10L, "SF1010", "ref-payment-123", PaymentMethod.CREDIT_CARD,
                PaymentStatus.COMPLETED, new BigDecimal("550.00"), "USD", "TXN-123",
                Instant.now(), "INV-2026-00001"
        );

        when(paymentService.getPaymentByReference("ref-payment-123")).thenReturn(response);

        mockMvc.perform(get("/api/payments/ref-payment-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.transactionId").value("TXN-123"));
    }
}
