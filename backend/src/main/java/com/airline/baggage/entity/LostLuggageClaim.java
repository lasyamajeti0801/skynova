package com.airline.baggage.entity;

import com.airline.baggage.enums.PirClaimStatus;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.Passenger;
import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "lost_luggage_claims")
public class LostLuggageClaim extends BaseEntity {

    @Column(name = "pir_reference", nullable = false, unique = true, length = 20)
    private String pirReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baggage_id")
    private BaggageItem baggage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Enumerated(EnumType.STRING)
    @Column(name = "claim_status", nullable = false, length = 30)
    private PirClaimStatus claimStatus = PirClaimStatus.FILED;

    @Column(name = "bag_description", nullable = false, columnDefinition = "TEXT")
    private String bagDescription;

    @Column(name = "delivery_address", columnDefinition = "TEXT")
    private String deliveryAddress;

    @Column(name = "contact_phone", length = 30)
    private String contactPhone;

    @Column(name = "compensation_amount", precision = 10, scale = 2)
    private BigDecimal compensationAmount = BigDecimal.ZERO;

    @Column(name = "filed_at", nullable = false)
    private Instant filedAt = Instant.now();

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    public LostLuggageClaim() {
    }

    public LostLuggageClaim(String pirReference, BaggageItem baggage, Booking booking,
                            Passenger passenger, Flight flight, String bagDescription,
                            String deliveryAddress, String contactPhone) {
        this.pirReference = pirReference;
        this.baggage = baggage;
        this.booking = booking;
        this.passenger = passenger;
        this.flight = flight;
        this.bagDescription = bagDescription;
        this.deliveryAddress = deliveryAddress;
        this.contactPhone = contactPhone;
        this.claimStatus = PirClaimStatus.FILED;
        this.compensationAmount = BigDecimal.ZERO;
        this.filedAt = Instant.now();
    }

    public String getPirReference() {
        return pirReference;
    }

    public void setPirReference(String pirReference) {
        this.pirReference = pirReference;
    }

    public BaggageItem getBaggage() {
        return baggage;
    }

    public void setBaggage(BaggageItem baggage) {
        this.baggage = baggage;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public PirClaimStatus getClaimStatus() {
        return claimStatus;
    }

    public void setClaimStatus(PirClaimStatus claimStatus) {
        this.claimStatus = claimStatus;
    }

    public String getBagDescription() {
        return bagDescription;
    }

    public void setBagDescription(String bagDescription) {
        this.bagDescription = bagDescription;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public BigDecimal getCompensationAmount() {
        return compensationAmount;
    }

    public void setCompensationAmount(BigDecimal compensationAmount) {
        this.compensationAmount = compensationAmount;
    }

    public Instant getFiledAt() {
        return filedAt;
    }

    public void setFiledAt(Instant filedAt) {
        this.filedAt = filedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
