package com.airline.aircraft.dto;

import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;

public class SeatDto {

    private Long id;
    private Long aircraftId;
    private String seatNumber;
    private CabinClass cabinClass;
    private SeatType seatType;
    private boolean active;

    public SeatDto() {
    }

    public SeatDto(Long id, Long aircraftId, String seatNumber, CabinClass cabinClass, SeatType seatType, boolean active) {
        this.id = id;
        this.aircraftId = aircraftId;
        this.seatNumber = seatNumber;
        this.cabinClass = cabinClass;
        this.seatType = seatType;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(Long aircraftId) {
        this.aircraftId = aircraftId;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
