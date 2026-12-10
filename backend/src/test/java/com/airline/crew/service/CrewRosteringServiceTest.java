package com.airline.crew.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.AircraftModel;
import com.airline.audit.service.AuditService;
import com.airline.crew.dto.AssignCrewRequest;
import com.airline.crew.dto.CreateCrewMemberRequest;
import com.airline.crew.dto.CrewMemberDto;
import com.airline.crew.dto.FtlComplianceResultDto;
import com.airline.crew.dto.RosterAssignmentDto;
import com.airline.crew.entity.CrewMember;
import com.airline.crew.entity.CrewRosterAssignment;
import com.airline.crew.enums.CrewRole;
import com.airline.crew.repository.CrewMemberRepository;
import com.airline.crew.repository.CrewRosterAssignmentRepository;
import com.airline.crew.service.impl.CrewRosteringServiceImpl;
import com.airline.exception.BusinessRuleException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrewRosteringServiceTest {

    @Mock
    private CrewMemberRepository crewRepository;
    @Mock
    private CrewRosterAssignmentRepository rosterRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private CrewRosteringService crewService;

    private CrewMember captain;
    private Flight flight;

    @BeforeEach
    void setUp() {
        crewService = new CrewRosteringServiceImpl(
                crewRepository,
                rosterRepository,
                flightRepository,
                auditService
        );

        captain = new CrewMember(
                "CRW-101", "Marcus", "Vance", "vance@aero.com", "555-1234",
                CrewRole.CAPTAIN, "Boeing 787 Dreamliner", "ATPL-1010",
                LocalDate.now().plusYears(2), LocalDate.now().plusYears(1),
                new BigDecimal("5000.00")
        );
        captain.setId(1L);
        // last duty ended 24 hours ago (well rested)
        captain.setLastDutyEnd(Instant.now().minus(24, ChronoUnit.HOURS));

        AircraftModel model = new AircraftModel("Boeing 787 Dreamliner", "Boeing", 280, 14000, 900);
        Aircraft aircraft = new Aircraft();
        aircraft.setModel(model);
        aircraft.setRegistrationNumber("N-AERO-01");

        flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF101");
        flight.setAircraft(aircraft);
        flight.setScheduledDepartureTime(Instant.now().plus(6, ChronoUnit.HOURS));
        flight.setScheduledArrivalTime(Instant.now().plus(12, ChronoUnit.HOURS));
    }

    @Test
    @DisplayName("Should successfully enroll crew member")
    void testCreateCrewMember_Success() {
        when(crewRepository.findByEmployeeId("CRW-999")).thenReturn(Optional.empty());
        when(crewRepository.findByEmail("new@aero.com")).thenReturn(Optional.empty());
        when(crewRepository.save(any(CrewMember.class))).thenAnswer(inv -> {
            CrewMember c = inv.getArgument(0);
            c.setId(99L);
            return c;
        });

        CreateCrewMemberRequest request = new CreateCrewMemberRequest(
                "CRW-999", "Sarah", "Connor", "new@aero.com", "555-9999",
                CrewRole.FIRST_OFFICER, "Boeing 787", "CPL-999",
                LocalDate.now().plusYears(2), LocalDate.now().plusYears(1), BigDecimal.ZERO
        );

        CrewMemberDto dto = crewService.createCrewMember(request);

        assertNotNull(dto);
        assertEquals("CRW-999", dto.getEmployeeId());
        assertEquals("Sarah Connor", dto.getFullName());
        verify(crewRepository).save(any(CrewMember.class));
    }

    @Test
    @DisplayName("Should pass FTL validation and assign crew to flight")
    void testAssignCrewToFlight_Success() {
        when(crewRepository.findById(1L)).thenReturn(Optional.of(captain));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(rosterRepository.findOverlappingAssignments(any(), any(), any())).thenReturn(Collections.emptyList());
        when(rosterRepository.findByCrewMemberIdAndFlightId(1L, 100L)).thenReturn(Optional.empty());

        when(rosterRepository.save(any(CrewRosterAssignment.class))).thenAnswer(inv -> {
            CrewRosterAssignment a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        AssignCrewRequest request = new AssignCrewRequest(1L, 100L, CrewRole.CAPTAIN);
        RosterAssignmentDto assignment = crewService.assignCrewToFlight(request);

        assertNotNull(assignment);
        assertEquals("Marcus Vance", assignment.getCrewName());
        assertEquals(CrewRole.CAPTAIN, assignment.getRoleOnFlight());
        verify(rosterRepository).save(any(CrewRosterAssignment.class));
    }

    @Test
    @DisplayName("Should fail FTL check if rest period is less than 10 hours")
    void testAssignCrewToFlight_InsufficientRest() {
        // Last duty ended only 2 hours before the report time
        Instant reportTime = flight.getScheduledDepartureTime().minus(90, ChronoUnit.MINUTES);
        captain.setLastDutyEnd(reportTime.minus(2, ChronoUnit.HOURS));

        when(crewRepository.findById(1L)).thenReturn(Optional.of(captain));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));

        FtlComplianceResultDto ftl = crewService.checkFtlCompliance(1L, 100L);

        assertFalse(ftl.isCompliant());
        assertTrue(ftl.getViolations().stream().anyMatch(v -> v.contains("Insufficient rest period")));

        AssignCrewRequest request = new AssignCrewRequest(1L, 100L, CrewRole.CAPTAIN);
        assertThrows(BusinessRuleException.class, () -> crewService.assignCrewToFlight(request));
    }

    @Test
    @DisplayName("Should fail FTL check if aircraft type rating doesn't match")
    void testAssignCrewToFlight_TypeRatingMismatch() {
        captain.setAircraftTypeRating("Airbus A320 Family Only");

        when(crewRepository.findById(1L)).thenReturn(Optional.of(captain));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));

        FtlComplianceResultDto ftl = crewService.checkFtlCompliance(1L, 100L);

        assertFalse(ftl.isCompliant());
        assertTrue(ftl.getViolations().stream().anyMatch(v -> v.contains("does not match flight aircraft")));
    }
}
