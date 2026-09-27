package com.airline.checkin.controller;

import com.airline.checkin.dto.BoardingPassDto;
import com.airline.checkin.service.CheckInService;
import com.airline.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/boarding-pass")
@Tag(name = "Digital Boarding Passes", description = "Endpoints for retrieving mobile and printable boarding passes with 2D barcode payloads")
public class BoardingPassController {

    private final CheckInService checkInService;

    public BoardingPassController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @GetMapping("/{boardingPassNumber}")
    @Operation(summary = "Get complete boarding pass by boarding pass number (e.g. BP-SF101-0001)")
    public ResponseEntity<ApiResponse<BoardingPassDto>> getBoardingPass(
            @PathVariable String boardingPassNumber) {
        BoardingPassDto bp = checkInService.getBoardingPassByNumber(boardingPassNumber);
        return ResponseEntity.ok(ApiResponse.ok(bp));
    }

    @GetMapping("/pnr/{pnr}/passenger/{passengerId}")
    @Operation(summary = "Get boarding pass for a specific passenger on a confirmed PNR")
    public ResponseEntity<ApiResponse<BoardingPassDto>> getBoardingPassByPassenger(
            @PathVariable String pnr,
            @PathVariable Long passengerId) {
        BoardingPassDto bp = checkInService.getBoardingPassByPnr(pnr, passengerId);
        return ResponseEntity.ok(ApiResponse.ok(bp));
    }
}
