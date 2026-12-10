package com.airline.brs.service;

import com.airline.audit.service.AuditService;
import com.airline.baggage.entity.BaggageItem;
import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.repository.BaggageItemRepository;
import com.airline.brs.dto.BaggageTrackingScanEventDto;
import com.airline.brs.dto.RecordBaggageScanRequest;
import com.airline.brs.entity.BaggageTrackingScanEvent;
import com.airline.brs.enums.BrsCheckpointType;
import com.airline.brs.repository.BaggageTrackingScanEventRepository;
import com.airline.brs.repository.SecurityScreeningLaneRepository;
import com.airline.brs.service.impl.BaggageReconciliationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BaggageReconciliationServiceTest {

    @Mock
    private BaggageTrackingScanEventRepository scanRepository;
    @Mock
    private SecurityScreeningLaneRepository laneRepository;
    @Mock
    private BaggageItemRepository baggageRepository;
    @Mock
    private AuditService auditService;

    private BaggageReconciliationService brsService;

    private BaggageItem baggage;

    @BeforeEach
    void setUp() {
        brsService = new BaggageReconciliationServiceImpl(
                scanRepository,
                laneRepository,
                baggageRepository,
                auditService
        );

        baggage = new BaggageItem();
        baggage.setId(10L);
        baggage.setTagNumber("BAG-98124");
        baggage.setWeightKg(new BigDecimal("22.50"));
        baggage.setStatus(BaggageStatus.CHECKED_IN);
    }

    @Test
    @DisplayName("Should record IATA Res 753 baggage scan and update baggage status to LOADED")
    void testRecordScan() {
        when(baggageRepository.findById(10L)).thenReturn(Optional.of(baggage));
        when(scanRepository.save(any(BaggageTrackingScanEvent.class))).thenAnswer(inv -> {
            BaggageTrackingScanEvent e = inv.getArgument(0);
            e.setId(50L);
            return e;
        });

        RecordBaggageScanRequest request = new RecordBaggageScanRequest(
                10L, BrsCheckpointType.AIRCRAFT_BULK_LOADED, "SCN-RAMP-01", "Stand B14 Aft Hold", true);

        BaggageTrackingScanEventDto result = brsService.recordScan(request);

        assertNotNull(result);
        assertEquals("BAG-98124", result.getTagNumber());
        assertEquals(BrsCheckpointType.AIRCRAFT_BULK_LOADED, result.getTrackingCheckpoint());
        assertEquals(BaggageStatus.LOADED, baggage.getStatus());
        verify(scanRepository).save(any(BaggageTrackingScanEvent.class));
    }
}
