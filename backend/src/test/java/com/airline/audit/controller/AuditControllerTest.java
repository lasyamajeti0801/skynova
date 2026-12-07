package com.airline.audit.controller;

import com.airline.audit.entity.AuditLog;
import com.airline.audit.service.AuditService;
import com.airline.common.dto.PageResponse;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AuditController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AuditControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuditService auditService;

    @Test
    @DisplayName("GET /api/audit - Retrieve paginated audit logs")
    void testGetAuditLogs() throws Exception {
        when(auditService.getAuditLogs(any()))
                .thenReturn(new PageResponse<AuditLog>(List.of(), 0, 20, 0, 0, true));

        mockMvc.perform(get("/api/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("GET /api/audit/entity/Booking - Retrieve entity audit trail")
    void testGetLogsByEntity() throws Exception {
        when(auditService.getAuditLogsByEntity(eq("Booking"), any()))
                .thenReturn(new PageResponse<AuditLog>(List.of(), 0, 20, 0, 0, true));

        mockMvc.perform(get("/api/audit/entity/Booking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
