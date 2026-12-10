package com.airline.crew.controller;

import com.airline.crew.dto.CreateCrewMemberRequest;
import com.airline.crew.dto.CrewMemberDto;
import com.airline.crew.enums.CrewRole;
import com.airline.crew.service.CrewRosteringService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = CrewController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class CrewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CrewRosteringService crewService;

    @Test
    @DisplayName("POST /api/crew - Enroll crew member")
    void testCreateCrewMember() throws Exception {
        CreateCrewMemberRequest request = new CreateCrewMemberRequest(
                "CRW-1001", "Marcus", "Vance", "vance@aero.com", "+1-555",
                CrewRole.CAPTAIN, "Boeing 787", "ATPL-101",
                LocalDate.now().plusYears(1), LocalDate.now().plusYears(1), BigDecimal.ZERO);

        CrewMemberDto response = new CrewMemberDto(
                1L, "CRW-1001", "Marcus", "Vance", "vance@aero.com", "+1-555",
                CrewRole.CAPTAIN, "Boeing 787", "ATPL-101",
                LocalDate.now().plusYears(1), LocalDate.now().plusYears(1),
                BigDecimal.ZERO, Instant.now(), true);

        when(crewService.createCrewMember(any())).thenReturn(response);

        mockMvc.perform(post("/api/crew")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employeeId").value("CRW-1001"))
                .andExpect(jsonPath("$.data.role").value("CAPTAIN"));
    }

    @Test
    @DisplayName("GET /api/crew - Retrieve all crew members")
    void testGetAllCrewMembers() throws Exception {
        CrewMemberDto c1 = new CrewMemberDto(
                1L, "CRW-1001", "Marcus", "Vance", "vance@aero.com", "+1-555",
                CrewRole.CAPTAIN, "Boeing 787", "ATPL-101",
                LocalDate.now().plusYears(1), LocalDate.now().plusYears(1),
                BigDecimal.ZERO, Instant.now(), true);

        when(crewService.getAllCrewMembers()).thenReturn(List.of(c1));

        mockMvc.perform(get("/api/crew"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].employeeId").value("CRW-1001"));
    }
}
