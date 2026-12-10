package com.airline.maintenance.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.AircraftModel;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.audit.service.AuditService;
import com.airline.maintenance.dto.AirworthinessCheckResultDto;
import com.airline.maintenance.dto.CloseMaintenanceLogRequest;
import com.airline.maintenance.dto.CreateMaintenanceLogRequest;
import com.airline.maintenance.dto.MaintenanceLogDto;
import com.airline.maintenance.entity.AircraftMaintenanceLog;
import com.airline.maintenance.enums.MaintenanceLogType;
import com.airline.maintenance.enums.MaintenanceStatus;
import com.airline.maintenance.enums.MelCategory;
import com.airline.maintenance.repository.AircraftMaintenanceLogRepository;
import com.airline.maintenance.service.impl.AircraftMaintenanceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AircraftMaintenanceServiceTest {

    @Mock
    private AircraftMaintenanceLogRepository logRepository;
    @Mock
    private AircraftRepository aircraftRepository;
    @Mock
    private AuditService auditService;

    private AircraftMaintenanceService maintenanceService;

    private Aircraft aircraft;
    private AircraftMaintenanceLog log;

    @BeforeEach
    void setUp() {
        maintenanceService = new AircraftMaintenanceServiceImpl(logRepository, aircraftRepository, auditService);

        AircraftModel model = new AircraftModel("Boeing 787 Dreamliner", "Boeing", 280, 14000, 900);
        aircraft = new Aircraft();
        aircraft.setId(5L);
        aircraft.setModel(model);
        aircraft.setRegistrationNumber("N-AERO-01");

        log = new AircraftMaintenanceLog(
                aircraft,
                "TLB-2026-00001",
                MaintenanceLogType.PILOT_SNAG_REPORT,
                "Hydraulic System B Leak",
                "Pressure loss observed on landing gear retraction",
                MelCategory.NONE,
                true,
                "Capt. Vance"
        );
        log.setId(10L);
    }

    @Test
    @DisplayName("Should file pilot defect log with grounding condition")
    void testCreateLog_Grounding() {
        when(aircraftRepository.findById(5L)).thenReturn(Optional.of(aircraft));
        when(logRepository.save(any(AircraftMaintenanceLog.class))).thenAnswer(inv -> {
            AircraftMaintenanceLog l = inv.getArgument(0);
            l.setId(10L);
            return l;
        });

        CreateMaintenanceLogRequest request = new CreateMaintenanceLogRequest(
                5L, MaintenanceLogType.PILOT_SNAG_REPORT, "Hydraulic Leak",
                "Severe hydraulic line B leak", MelCategory.NONE, true, "Capt. Vance");

        MaintenanceLogDto dto = maintenanceService.createLog(request);

        assertNotNull(dto);
        assertTrue(dto.isGrounding());
        assertEquals(MaintenanceStatus.OPEN, dto.getStatus());
        assertTrue(dto.getLogNumber().startsWith("TLB-"));
        verify(logRepository).save(any(AircraftMaintenanceLog.class));
    }

    @Test
    @DisplayName("Should detect non-airworthy aircraft when active grounding logs exist")
    void testCheckAircraftAirworthiness_Grounded() {
        when(aircraftRepository.findById(5L)).thenReturn(Optional.of(aircraft));
        when(logRepository.findByAircraftIdOrderByReportedAtDesc(5L)).thenReturn(List.of(log));

        AirworthinessCheckResultDto result = maintenanceService.checkAircraftAirworthiness(5L);

        assertNotNull(result);
        assertFalse(result.isAirworthy());
        assertEquals(1, result.getActiveGroundingLogCount());
    }

    @Test
    @DisplayName("Should close maintenance log with engineer signoff and restore airworthiness")
    void testCloseLog_Success() {
        when(logRepository.findByLogNumber("TLB-2026-00001")).thenReturn(Optional.of(log));
        when(logRepository.save(any(AircraftMaintenanceLog.class))).thenAnswer(inv -> inv.getArgument(0));

        CloseMaintenanceLogRequest request = new CloseMaintenanceLogRequest(
                MaintenanceStatus.CLOSED, "Eng. Paulson", "Replaced hydraulic seal and pressure tested at 3000 PSI");

        MaintenanceLogDto dto = maintenanceService.closeLog("TLB-2026-00001", request);

        assertNotNull(dto);
        assertEquals(MaintenanceStatus.CLOSED, dto.getStatus());
        assertEquals("Eng. Paulson", dto.getCertifiedByEngineer());
        assertNotNull(dto.getClosedAt());
    }
}
