package com.airline.aircraft.entity;

import com.airline.aircraft.enums.AircraftStatus;
import com.airline.airline.entity.Airline;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Physical airframe unit registered in an airline fleet.
 */
@Entity
@Table(name = "aircraft")
public class Aircraft extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airline_id", nullable = false)
    private Airline airline;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private AircraftModel model;

    @Column(name = "registration_number", nullable = false, unique = true, length = 20)
    private String registrationNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AircraftStatus status = AircraftStatus.AVAILABLE;

    @Column(name = "manufacture_date", nullable = false)
    private LocalDate manufactureDate;

    @Column(name = "total_flight_hours", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalFlightHours = BigDecimal.ZERO;

    @OneToMany(mappedBy = "aircraft", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seat> seats = new ArrayList<>();

    public Aircraft() {
    }

    public Aircraft(Airline airline, AircraftModel model, String registrationNumber,
                    AircraftStatus status, LocalDate manufactureDate) {
        this.airline = airline;
        this.model = model;
        this.registrationNumber = registrationNumber;
        this.status = status != null ? status : AircraftStatus.AVAILABLE;
        this.manufactureDate = manufactureDate;
        this.totalFlightHours = BigDecimal.ZERO;
    }

    public Airline getAirline() {
        return airline;
    }

    public void setAirline(Airline airline) {
        this.airline = airline;
    }

    public AircraftModel getModel() {
        return model;
    }

    public void setModel(AircraftModel model) {
        this.model = model;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public AircraftStatus getStatus() {
        return status;
    }

    public void setStatus(AircraftStatus status) {
        this.status = status;
    }

    public LocalDate getManufactureDate() {
        return manufactureDate;
    }

    public void setManufactureDate(LocalDate manufactureDate) {
        this.manufactureDate = manufactureDate;
    }

    public BigDecimal getTotalFlightHours() {
        return totalFlightHours;
    }

    public void setTotalFlightHours(BigDecimal totalFlightHours) {
        this.totalFlightHours = totalFlightHours;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }
}
