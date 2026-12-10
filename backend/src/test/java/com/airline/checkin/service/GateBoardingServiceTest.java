package com.airline.checkin.service;

import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.CabinClass;
import com.airline.airport.repository.GateRepository;
import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.Passenger;
import com.airline.checkin.dto.BoardingManifestDto;
import com.airline.checkin.dto.GateScanRequest;
import com.airline.checkin.dto.GateScanResponse;
import com.airline.checkin.entity.BoardingPass;
import com.airline.checkin.entity.CheckInRecord;
import com.airline.checkin.enums.CheckInStatus;
import com.airline.checkin.repository.BoardingPassRepository;
import com.airline.checkin.repository.CheckInRecordRepository;
import com.airline.checkin.service.impl.GateBoardingServiceImpl;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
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
class GateBoardingServiceTest {

    @Mock
    private CheckInRecordRepository checkInRepository;
    @Mock
    private BoardingPassRepository boardingPassRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private GateRepository gateRepository;
    @Mock
    private AuditService auditService;

    private GateBoardingService gateBoardingService;

    private CheckInRecord record;
    private BoardingPass boardingPass;
    private Flight flight;
    private Passenger passenger;

    @BeforeEach
    void setUp() {
        gateBoardingService = new GateBoardingServiceImpl(
                checkInRepository,
                boardingPassRepository,
                flightRepository,
                gateRepository,
                auditService
        );

        flight = new Flight();
        flight.setId(10L);
        flight.setFlightNumber("SF202");

        passenger = new Passenger();
        passenger.setId(1L);
        passenger.setFirstName("Sarah");
        passenger.setLastName("Connor");

        Seat seat = new Seat();
        seat.setSeatNumber("12B");
        seat.setCabinClass(CabinClass.ECONOMY);

        record = new CheckInRecord();
        record.setId(100L);
        record.setFlight(flight);
        record.setPassenger(passenger);
        record.setSeat(seat);
        record.setSequenceNumber(15);
        record.setCheckInStatus(CheckInStatus.CHECKED_IN);
        record.setBarcodePayload("M1CONNOR/SARAH        EKL8899 JFKLHRSF 0202 248Y012B0015 147");

        boardingPass = new BoardingPass();
        boardingPass.setCheckInRecord(record);
        boardingPass.setBoardingPassNumber("BP-SF202-0015");
        boardingPass.setBoardingGroup("GROUP 3");
    }

    @Test
    @DisplayName("Should successfully scan boarding pass and transition status to BOARDED")
    void testScanBoardingPass_Success() {
        when(checkInRepository.findByBarcodePayload(record.getBarcodePayload())).thenReturn(Optional.of(record));
        when(boardingPassRepository.findByCheckInRecordId(100L)).thenReturn(Optional.of(boardingPass));

        GateScanRequest request = new GateScanRequest(record.getBarcodePayload(), null, "gate_agent_1");
        GateScanResponse response = gateBoardingService.scanBoardingPass(request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("BOARDED", response.getStatus());
        assertEquals("Sarah Connor", response.getPassengerName());
        assertEquals("SF202", response.getFlightNumber());
        assertEquals("12B", response.getSeatNumber());
        assertEquals(CheckInStatus.BOARDED, record.getCheckInStatus());
        verify(checkInRepository).save(record);
    }

    @Test
    @DisplayName("Should reject already boarded pass as duplicate scan")
    void testScanBoardingPass_DuplicateScan() {
        record.setCheckInStatus(CheckInStatus.BOARDED);
        record.setBoardedAt(Instant.now().minusSeconds(300));

        when(checkInRepository.findByBarcodePayload(record.getBarcodePayload())).thenReturn(Optional.of(record));
        when(boardingPassRepository.findByCheckInRecordId(100L)).thenReturn(Optional.of(boardingPass));

        GateScanRequest request = new GateScanRequest(record.getBarcodePayload(), null, "gate_agent_1");
        GateScanResponse response = gateBoardingService.scanBoardingPass(request);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("DUPLICATE_SCAN", response.getStatus());
    }

    @Test
    @DisplayName("Should reconcile live flight manifest and calculate boarding completion metrics")
    void testGetBoardingManifest() {
        when(flightRepository.findById(10L)).thenReturn(Optional.of(flight));

        CheckInRecord r1 = new CheckInRecord();
        r1.setId(1L);
        r1.setPassenger(passenger);
        r1.setSeat(record.getSeat());
        r1.setCheckInStatus(CheckInStatus.BOARDED);

        CheckInRecord r2 = new CheckInRecord();
        r2.setId(2L);
        Passenger p2 = new Passenger();
        p2.setFirstName("John");
        p2.setLastName("Doe");
        r2.setPassenger(p2);
        r2.setSeat(record.getSeat());
        r2.setCheckInStatus(CheckInStatus.CHECKED_IN);

        when(checkInRepository.findByFlightId(10L)).thenReturn(List.of(r1, r2));

        BoardingManifestDto manifest = gateBoardingService.getBoardingManifest(10L);

        assertNotNull(manifest);
        assertEquals(2, manifest.getTotalCheckedIn());
        assertEquals(1, manifest.getTotalBoarded());
        assertEquals(1, manifest.getRemainingToBoard());
        assertEquals(50.0, manifest.getBoardingCompletionRate());
    }
}
