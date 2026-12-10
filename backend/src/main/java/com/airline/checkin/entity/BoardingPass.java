package com.airline.checkin.entity;

import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "boarding_passes")
public class BoardingPass extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "check_in_record_id", nullable = false, unique = true)
    private CheckInRecord checkInRecord;

    @Column(name = "boarding_pass_number", nullable = false, unique = true, length = 36)
    private String boardingPassNumber;

    @Column(name = "barcode_data", nullable = false, columnDefinition = "TEXT")
    private String barcodeData;

    @Column(name = "electronic_ticket_number", nullable = false, length = 30)
    private String electronicTicketNumber;

    @Column(name = "boarding_time", nullable = false)
    private Instant boardingTime;

    @Column(name = "gate_closing_time", nullable = false)
    private Instant gateClosingTime;

    @Column(name = "boarding_group", nullable = false, length = 10)
    private String boardingGroup = "GROUP 3";

    public BoardingPass() {
    }

    public BoardingPass(CheckInRecord checkInRecord, String boardingPassNumber,
                        String barcodeData, String electronicTicketNumber,
                        Instant boardingTime, Instant gateClosingTime, String boardingGroup) {
        this.checkInRecord = checkInRecord;
        this.boardingPassNumber = boardingPassNumber;
        this.barcodeData = barcodeData;
        this.electronicTicketNumber = electronicTicketNumber;
        this.boardingTime = boardingTime;
        this.gateClosingTime = gateClosingTime;
        this.boardingGroup = boardingGroup != null ? boardingGroup : "GROUP 3";
    }

    public CheckInRecord getCheckInRecord() {
        return checkInRecord;
    }

    public void setCheckInRecord(CheckInRecord checkInRecord) {
        this.checkInRecord = checkInRecord;
    }

    public String getBoardingPassNumber() {
        return boardingPassNumber;
    }

    public void setBoardingPassNumber(String boardingPassNumber) {
        this.boardingPassNumber = boardingPassNumber;
    }

    public String getBarcodeData() {
        return barcodeData;
    }

    public void setBarcodeData(String barcodeData) {
        this.barcodeData = barcodeData;
    }

    public String getElectronicTicketNumber() {
        return electronicTicketNumber;
    }

    public void setElectronicTicketNumber(String electronicTicketNumber) {
        this.electronicTicketNumber = electronicTicketNumber;
    }

    public Instant getBoardingTime() {
        return boardingTime;
    }

    public void setBoardingTime(Instant boardingTime) {
        this.boardingTime = boardingTime;
    }

    public Instant getGateClosingTime() {
        return gateClosingTime;
    }

    public void setGateClosingTime(Instant gateClosingTime) {
        this.gateClosingTime = gateClosingTime;
    }

    public String getBoardingGroup() {
        return boardingGroup;
    }

    public void setBoardingGroup(String boardingGroup) {
        this.boardingGroup = boardingGroup;
    }
}
