package com.airline.ramp.service;

import com.airline.airport.entity.Airport;
import com.airline.audit.service.AuditService;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.ramp.dto.AircraftTurnaroundScheduleDto;
import com.airline.ramp.dto.GroundSupportEquipmentDto;
import com.airline.ramp.dto.UpdateTurnaroundMilestoneRequest;
import com.airline.ramp.entity.AircraftTurnaroundSchedule;
import com.airline.ramp.entity.GroundSupportEquipment;
import com.airline.ramp.enums.GseEquipmentType;
import com.airline.ramp.enums.GseTelematicsStatus;
import com.airline.ramp.enums.TurnaroundMilestoneStatus;
import com.airline.ramp.repository.AircraftDeicingLogRepository;
import com.airline.ramp.repository.AircraftTurnaroundScheduleRepository;
import com.airline.ramp.repository.GroundSupportEquipmentRepository;
import com.airline.ramp.service.impl.RampTurnaroundServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RampTurnaroundServiceTest {

    @Mock
    private AircraftTurnaroundScheduleRepository turnaroundRepository;
    @Mock
    private GroundSupportEquipmentRepository gseRepository;
    @Mock
    private AircraftDeicingLogRepository deicingRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private RampTurnaroundService rampService;

    private Flight flight;
    private Airport origin;
    private Airport destination;
    private GroundSupportEquipment gse;

    @BeforeEach
    void setUp() {
        rampService = new RampTurnaroundServiceImpl(
                turnaroundRepository,
                gseRepository,
                deicingRepository,
                flightRepository,
                auditService
        );

        origin = new Airport();
        origin.setId(1L);
        origin.setIataCode("JFK");

        destination = new Airport();
        destination.setId(2L);
        destination.setIataCode("LHR");

        com.airline.flight.entity.Route route = new com.airline.flight.entity.Route();
        route.setOriginAirport(origin);
        route.setDestinationAirport(destination);

        flight = new Flight();
        flight.setId(5L);
        flight.setFlightNumber("SK-101");
        flight.setRoute(route);

        gse = new GroundSupportEquipment();
        gse.setId(15L);
        gse.setAirport(origin);
        gse.setGseCode("TUG-01");
        gse.setEquipmentType(GseEquipmentType.PUSHBACK_TUG);
        gse.setFuelBatteryPercent(95);
        gse.setTelematicsStatus(GseTelematicsStatus.AVAILABLE);
    }

    @Test
    @DisplayName("Should initialize turnaround schedule for flight if absent")
    void testGetOrCreateTurnaround() {
        when(flightRepository.findById(5L)).thenReturn(Optional.of(flight));
        when(turnaroundRepository.findByFlightId(5L)).thenReturn(Optional.empty());
        when(turnaroundRepository.save(any(AircraftTurnaroundSchedule.class))).thenAnswer(inv -> {
            AircraftTurnaroundSchedule s = inv.getArgument(0);
            s.setId(50L);
            return s;
        });

        AircraftTurnaroundScheduleDto result = rampService.getOrCreateTurnaround(5L);

        assertNotNull(result);
        assertEquals(5L, result.getFlightId());
        assertEquals("SK-101", result.getFlightNumber());
        assertEquals(0, result.getCompletionPercentage());
        verify(turnaroundRepository).save(any(AircraftTurnaroundSchedule.class));
    }

    @Test
    @DisplayName("Should update turnaround milestones and compute completion percentage")
    void testUpdateMilestone() {
        AircraftTurnaroundSchedule existing = new AircraftTurnaroundSchedule(flight, 45);
        existing.setId(50L);

        when(flightRepository.findById(5L)).thenReturn(Optional.of(flight));
        when(turnaroundRepository.findByFlightId(5L)).thenReturn(Optional.of(existing));
        when(turnaroundRepository.save(any(AircraftTurnaroundSchedule.class))).thenReturn(existing);

        UpdateTurnaroundMilestoneRequest request = new UpdateTurnaroundMilestoneRequest(
                5L,
                TurnaroundMilestoneStatus.COMPLETED,
                TurnaroundMilestoneStatus.COMPLETED,
                TurnaroundMilestoneStatus.COMPLETED,
                null, null, null, null);

        AircraftTurnaroundScheduleDto result = rampService.updateMilestone(request);

        assertNotNull(result);
        assertEquals(50, result.getCompletionPercentage()); // 3 out of 6 completed = 50%
        verify(turnaroundRepository).save(any(AircraftTurnaroundSchedule.class));
    }

    @Test
    @DisplayName("Should dispatch GSE equipment to airport gate")
    void testAssignGseToGate() {
        when(gseRepository.findByGseCode("TUG-01")).thenReturn(Optional.of(gse));
        when(gseRepository.save(any(GroundSupportEquipment.class))).thenReturn(gse);

        GroundSupportEquipmentDto result = rampService.assignGseToGate("TUG-01", "Gate B14");

        assertNotNull(result);
        assertEquals("Gate B14", result.getAssignedGate());
        assertEquals(GseTelematicsStatus.ASSIGNED_TO_GATE, result.getTelematicsStatus());
    }
}
