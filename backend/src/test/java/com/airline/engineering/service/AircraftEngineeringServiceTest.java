package com.airline.engineering.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.audit.service.AuditService;
import com.airline.engineering.dto.AircraftTechLogEntryDto;
import com.airline.engineering.dto.CreateTechLogEntryRequest;
import com.airline.engineering.entity.AircraftTechLogEntry;
import com.airline.engineering.enums.MelCategory;
import com.airline.engineering.repository.AircraftRotablePartRepository;
import com.airline.engineering.repository.AircraftTechLogEntryRepository;
import com.airline.engineering.service.impl.AircraftEngineeringServiceImpl;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AircraftEngineeringServiceTest {

    @Mock
    private AircraftTechLogEntryRepository techLogRepository;
    @Mock
    private AircraftRotablePartRepository partRepository;
    @Mock
    private AircraftRepository aircraftRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private AircraftEngineeringService engineeringService;

    private Aircraft aircraft;
    private AircraftTechLogEntry entry;

    @BeforeEach
    void setUp() {
        engineeringService = new AircraftEngineeringServiceImpl(
                techLogRepository,
                partRepository,
                aircraftRepository,
                flightRepository,
                auditService
        );

        aircraft = new Aircraft();
        aircraft.setId(1L);
        aircraft.setRegistrationNumber("N101AA");

        entry = new AircraftTechLogEntry(
                aircraft,
                "TL-2026-A1B2C3",
                null,
                "Hydraulic System B electric motor pump pressure light illuminated",
                "MEL 29-11-01",
                MelCategory.CAT_C,
                "Deactivated per MEL procedure",
                "AME-99120",
                true
        );
        entry.setId(10L);
    }

    @Test
    @DisplayName("Should create technical logbook defect entry with MEL deferral")
    void testCreateTechLogEntry() {
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(techLogRepository.save(any(AircraftTechLogEntry.class))).thenAnswer(inv -> {
            AircraftTechLogEntry e = inv.getArgument(0);
            e.setId(100L);
            return e;
        });

        CreateTechLogEntryRequest request = new CreateTechLogEntryRequest(
                1L, null, "Hydraulic B pump light", "MEL 29-11-01", MelCategory.CAT_C,
                "Deactivated per MEL", "AME-99120", true);

        AircraftTechLogEntryDto result = engineeringService.createTechLogEntry(request);

        assertNotNull(result);
        assertTrue(result.getLogNumber().startsWith("TL-"));
        assertEquals("N101AA", result.getTailNumber());
        assertTrue(result.isDeferralOpen());
        verify(techLogRepository).save(any(AircraftTechLogEntry.class));
    }

    @Test
    @DisplayName("Should rectify and close open deferral")
    void testCloseDeferral() {
        when(techLogRepository.findByLogNumber("TL-2026-A1B2C3")).thenReturn(Optional.of(entry));
        when(techLogRepository.save(any(AircraftTechLogEntry.class))).thenReturn(entry);

        AircraftTechLogEntryDto result = engineeringService.closeDeferral(
                "TL-2026-A1B2C3", "Replaced pressure switch. Operational test satisfactory.", "AME-88210");

        assertNotNull(result);
        assertFalse(result.isDeferralOpen());
        assertEquals("AME-88210", result.getLicensedEngineerLicenseNumber());
        verify(techLogRepository).save(any(AircraftTechLogEntry.class));
    }
}
