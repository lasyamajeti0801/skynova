package com.airline.checkin.service;

import com.airline.checkin.dto.BoardingPassDto;
import com.airline.checkin.dto.CheckInRequest;
import com.airline.checkin.dto.CheckInResponseDto;

import java.util.List;

public interface CheckInService {

    CheckInResponseDto checkInPassenger(CheckInRequest request);

    BoardingPassDto getBoardingPassByPnr(String pnr, Long passengerId);

    BoardingPassDto getBoardingPassByNumber(String boardingPassNumber);

    List<BoardingPassDto> getBoardingPassesForBooking(String pnr);
}
