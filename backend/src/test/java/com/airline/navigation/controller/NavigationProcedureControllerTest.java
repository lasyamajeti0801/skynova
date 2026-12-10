package com.airline.navigation.controller;

import com.airline.navigation.dto.NavigationProcedureDto;
import com.airline.navigation.service.NavigationProcedureService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = NavigationProcedureController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class NavigationProcedureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NavigationProcedureService procedureService;

    @Test
    @DisplayName("GET /api/navigation/procedures/1 - List SID/STAR procedures for airport")
    void testGetProcedures() throws Exception {
        NavigationProcedureDto proc = new NavigationProcedureDto();
        proc.setId(1L);
        proc.setProcedureName("IGL28R");
        when(procedureService.getProceduresByAirport(1L)).thenReturn(List.of(proc));

        mockMvc.perform(get("/api/navigation/procedures/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].procedureName").value("IGL28R"));
    }

    @Test
    @DisplayName("GET /api/navigation/procedure/1 - Retrieve procedure detail")
    void testGetProcedure() throws Exception {
        NavigationProcedureDto proc = new NavigationProcedureDto();
        proc.setId(1L);
        proc.setProcedureName("IGL28R");
        when(procedureService.getProcedureById(1L)).thenReturn(proc);

        mockMvc.perform(get("/api/navigation/procedure/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.procedureName").value("IGL28R"));
    }
}
