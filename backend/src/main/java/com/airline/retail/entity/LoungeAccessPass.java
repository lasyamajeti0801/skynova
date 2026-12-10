package com.airline.retail.entity;

import com.airline.booking.entity.Booking;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "lounge_access_passes")
public class LoungeAccessPass extends BaseEntity {

    @Column(name = "pass_number", nullable = false, unique = true, length = 30)
    private String passNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lounge_id", nullable = false)
    private AirportLounge lounge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(name = "passenger_name", nullable = false, length = 100)
    private String passengerName;

    @Column(name = "pass_type", nullable = false, length = 20)
    private String passType = "PURCHASED_PASS";

    @Column(name = "valid_date", nullable = false)
    private LocalDate validDate;

    @Column(name = "is_checked_in", nullable = false)
    private boolean isCheckedIn = false;

    @Column(name = "checked_in_at")
    private Instant checkedInAt;

    public LoungeAccessPass() {
    }

    public LoungeAccessPass(String passNumber, AirportLounge lounge, Booking booking,
                            String passengerName, String passType, LocalDate validDate) {
        this.passNumber = passNumber;
        this.lounge = lounge;
        this.booking = booking;
        this.passengerName = passengerName;
        this.passType = passType != null ? passType : "PURCHASED_PASS";
        this.validDate = validDate != null ? validDate : LocalDate.now();
        this.isCheckedIn = false;
    }

    public String getPassNumber() {
        return passNumber;
    }

    public void setPassNumber(String passNumber) {
        this.passNumber = passNumber;
    }

    public AirportLounge getLounge() {
        return lounge;
    }

    public void setLounge(AirportLounge lounge) {
        this.lounge = lounge;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPassType() {
        return passType;
    }

    public void setPassType(String passType) {
        this.passType = passType;
    }

    public LocalDate getValidDate() {
        return validDate;
    }

    public void setValidDate(LocalDate validDate) {
        this.validDate = validDate;
    }

    public boolean isCheckedIn() {
        return isCheckedIn;
    }

    public void setCheckedIn(boolean checkedIn) {
        isCheckedIn = checkedIn;
    }

    public Instant getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(Instant checkedInAt) {
        this.checkedInAt = checkedInAt;
    }
}
