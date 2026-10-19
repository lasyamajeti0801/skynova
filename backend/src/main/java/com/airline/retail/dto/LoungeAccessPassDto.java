package com.airline.retail.dto;

import java.time.Instant;
import java.time.LocalDate;

public class LoungeAccessPassDto {

    private Long id;
    private String passNumber;
    private Long loungeId;
    private String loungeName;
    private String terminal;
    private Long bookingId;
    private String passengerName;
    private String passType;
    private LocalDate validDate;
    private boolean isCheckedIn;
    private Instant checkedInAt;

    public LoungeAccessPassDto() {
    }

    public LoungeAccessPassDto(Long id, String passNumber, Long loungeId,
                               String loungeName, String terminal, Long bookingId,
                               String passengerName, String passType, LocalDate validDate,
                               boolean isCheckedIn, Instant checkedInAt) {
        this.id = id;
        this.passNumber = passNumber;
        this.loungeId = loungeId;
        this.loungeName = loungeName;
        this.terminal = terminal;
        this.bookingId = bookingId;
        this.passengerName = passengerName;
        this.passType = passType;
        this.validDate = validDate;
        this.isCheckedIn = isCheckedIn;
        this.checkedInAt = checkedInAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPassNumber() {
        return passNumber;
    }

    public void setPassNumber(String passNumber) {
        this.passNumber = passNumber;
    }

    public Long getLoungeId() {
        return loungeId;
    }

    public void setLoungeId(Long loungeId) {
        this.loungeId = loungeId;
    }

    public String getLoungeName() {
        return loungeName;
    }

    public void setLoungeName(String loungeName) {
        this.loungeName = loungeName;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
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
