package com.airline.checkin.controller;

import com.airline.checkin.dto.BoardingPassDto;
import com.airline.checkin.dto.CheckInRequest;
import com.airline.checkin.dto.CheckInResponseDto;
import com.airline.checkin.service.CheckInService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = CheckInController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class CheckInControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CheckInService checkInService;

    @Test
    @DisplayName("POST /api/checkin - Check in passenger and issue boarding pass")
    void testCheckIn() throws Exception {
        CheckInRequest request = new CheckInRequest("SF1234", 10L, 5L, 25L, 1, new BigDecimal("20.00"));

        CheckInResponseDto response = new CheckInResponseDto(
                1L, "SF1234", "John Traveler", "SF101", "JFK", "LHR",
                "12B", 1, 100L, "BP-SF101-0001", "BARCODE-DATA",
                Instant.now(), Instant.now().plusSeconds(1800), "A4", "GROUP 3"
        );

        when(checkInService.checkInPassenger(any())).thenReturn(response);

        mockMvc.perform(post("/api/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pnr").value("SF1234"))
                .andExpect(jsonPath("$.data.sequenceNumber").value(1))
                .andExpect(jsonPath("$.data.boardingPassNumber").value("BP-SF101-0001"));
    }

    @Test
    @DisplayName("GET /api/checkin/booking/{pnr} - Get boarding passes for booking")
    void testGetBookingBoardingPasses() throws Exception {
        BoardingPassDto bp = new BoardingPassDto();
        bp.setBoardingPassNumber("BP-SF101-0001");
        bp.setPnr("SF1234");
        bp.setPassengerName("John Traveler");

        when(checkInService.getBoardingPassesForBooking("SF1234")).thenReturn(List.of(bp));

        mockMvc.perform(get("/api/checkin/booking/SF1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].pnr").value("SF1234"))
                .andExpect(jsonPath("$.data[0].boardingPassNumber").value("BP-SF101-0001"));
    }
}
