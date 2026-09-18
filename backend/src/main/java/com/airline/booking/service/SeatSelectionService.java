package com.airline.booking.service;

import com.airline.booking.dto.LockSeatRequest;
import com.airline.booking.dto.LockSeatResponse;
import com.airline.booking.dto.SeatMapItemDto;

import java.util.List;

public interface SeatSelectionService {

    List<SeatMapItemDto> getSeatMapForFlight(Long flightId);

    LockSeatResponse lockSeat(LockSeatRequest request);

    void releaseSeatLock(Long flightId, Long seatId);
}
