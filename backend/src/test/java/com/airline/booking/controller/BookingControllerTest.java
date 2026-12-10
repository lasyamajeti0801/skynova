package com.airline.booking.controller;

import com.airline.aircraft.enums.CabinClass;
import com.airline.booking.dto.BookingDetailDto;
import com.airline.booking.dto.BookingDto;
import com.airline.booking.dto.CreateBookingRequest;
import com.airline.booking.dto.PassengerDto;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.enums.PassengerType;
import com.airline.booking.service.BookingService;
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
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = BookingController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookingService bookingService;

    @Test
    @DisplayName("POST /api/bookings - Create booking and return 201 with PNR")
    void testCreateBooking() throws Exception {
        PassengerDto p = new PassengerDto(
                "MR", "David", "Miller", LocalDate.of(1988, 3, 15),
                "MALE", "P55667788", null, "US", PassengerType.ADULT, null
        );
        CreateBookingRequest request = new CreateBookingRequest(
                List.of(10L), CabinClass.ECONOMY, "david@test.com", "+1 555-0199", List.of(p)
        );

        BookingDto response = new BookingDto(
                1L, "KL82M9", "david@test.com", "+1 555-0199", BookingStatus.INITIATED,
                new BigDecimal("520.00"), "USD", "ref-1234", 1, List.of("SF101"), Instant.now()
        );

        when(bookingService.createBooking(any(), any())).thenReturn(response);

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pnr").value("KL82M9"));
    }

    @Test
    @DisplayName("GET /api/bookings/{pnr} - Lookup reservation by PNR")
    void testGetBookingByPnr() throws Exception {
        BookingDetailDto detail = new BookingDetailDto(
                1L, "KL82M9", "david@test.com", "+1 555-0199", BookingStatus.CONFIRMED,
                new BigDecimal("520.00"), "USD", "ref-1234", Collections.emptyList(),
                Collections.emptyList(), Instant.now()
        );

        when(bookingService.getBookingByPnr("KL82M9")).thenReturn(detail);

        mockMvc.perform(get("/api/bookings/KL82M9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pnr").value("KL82M9"));
    }
}
