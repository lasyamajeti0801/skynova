package com.airline.booking.dto;

import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;

import java.math.BigDecimal;

public class SeatMapItemDto {

    private Long seatId;
    private String seatNumber;
    private CabinClass cabinClass;
    private SeatType seatType;
    private String status; // "AVAILABLE", "LOCKED", "OCCUPIED"
    private BigDecimal seatPrice;

    public SeatMapItemDto() {
    }

    public SeatMapItemDto(Long seatId, String seatNumber, CabinClass cabinClass,
                          SeatType seatType, String status, BigDecimal seatPrice) {
        this.seatId = seatId;
        this.seatNumber = seatNumber;
        this.cabinClass = cabinClass;
        this.seatType = seatType;
        this.status = status;
        this.seatPrice = seatPrice;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public CabinClass getCabinClass() {
        return cabinClass;
    }

    public void setCabinClass(CabinClass cabinClass) {
        this.cabinClass = cabinClass;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public void setSeatType(SeatType seatType) {
        this.seatType = seatType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getSeatPrice() {
        return seatPrice;
    }

    public void setSeatPrice(BigDecimal seatPrice) {
        this.seatPrice = seatPrice;
    }
}
