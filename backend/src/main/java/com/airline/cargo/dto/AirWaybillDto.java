package com.airline.cargo.dto;

import com.airline.cargo.enums.AwbStatus;
import com.airline.cargo.enums.SpecialHandlingCode;

import java.math.BigDecimal;
import java.time.Instant;

public class AirWaybillDto {

    private Long id;
    private String awbNumber;
    private Long flightId;
    private String flightNumber;
    private Long originAirportId;
    private String originIata;
    private Long destinationAirportId;
    private String destinationIata;
    private String shipperName;
    private String consigneeName;
    private int piecesCount;
    private BigDecimal grossWeightKg;
    private BigDecimal chargeableWeightKg;
    private BigDecimal declaredValueCustoms;
    private String natureOfGoods;
    private SpecialHandlingCode specialHandlingCode;
    private String specialHandlingDescription;
    private AwbStatus awbStatus;
    private Instant createdAt;

    public AirWaybillDto() {
    }

    public AirWaybillDto(Long id, String awbNumber, Long flightId, String flightNumber,
                         Long originAirportId, String originIata, Long destinationAirportId,
                         String destinationIata, String shipperName, String consigneeName,
                         int piecesCount, BigDecimal grossWeightKg, BigDecimal chargeableWeightKg,
                         BigDecimal declaredValueCustoms, String natureOfGoods,
                         SpecialHandlingCode specialHandlingCode, String specialHandlingDescription,
                         AwbStatus awbStatus, Instant createdAt) {
        this.id = id;
        this.awbNumber = awbNumber;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.originAirportId = originAirportId;
        this.originIata = originIata;
        this.destinationAirportId = destinationAirportId;
        this.destinationIata = destinationIata;
        this.shipperName = shipperName;
        this.consigneeName = consigneeName;
        this.piecesCount = piecesCount;
        this.grossWeightKg = grossWeightKg;
        this.chargeableWeightKg = chargeableWeightKg;
        this.declaredValueCustoms = declaredValueCustoms;
        this.natureOfGoods = natureOfGoods;
        this.specialHandlingCode = specialHandlingCode;
        this.specialHandlingDescription = specialHandlingDescription;
        this.awbStatus = awbStatus;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAwbNumber() {
        return awbNumber;
    }

    public void setAwbNumber(String awbNumber) {
        this.awbNumber = awbNumber;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public Long getOriginAirportId() {
        return originAirportId;
    }

    public void setOriginAirportId(Long originAirportId) {
        this.originAirportId = originAirportId;
    }

    public String getOriginIata() {
        return originIata;
    }

    public void setOriginIata(String originIata) {
        this.originIata = originIata;
    }

    public Long getDestinationAirportId() {
        return destinationAirportId;
    }

    public void setDestinationAirportId(Long destinationAirportId) {
        this.destinationAirportId = destinationAirportId;
    }

    public String getDestinationIata() {
        return destinationIata;
    }

    public void setDestinationIata(String destinationIata) {
        this.destinationIata = destinationIata;
    }

    public String getShipperName() {
        return shipperName;
    }

    public void setShipperName(String shipperName) {
        this.shipperName = shipperName;
    }

    public String getConsigneeName() {
        return consigneeName;
    }

    public void setConsigneeName(String consigneeName) {
        this.consigneeName = consigneeName;
    }

    public int getPiecesCount() {
        return piecesCount;
    }

    public void setPiecesCount(int piecesCount) {
        this.piecesCount = piecesCount;
    }

    public BigDecimal getGrossWeightKg() {
        return grossWeightKg;
    }

    public void setGrossWeightKg(BigDecimal grossWeightKg) {
        this.grossWeightKg = grossWeightKg;
    }

    public BigDecimal getChargeableWeightKg() {
        return chargeableWeightKg;
    }

    public void setChargeableWeightKg(BigDecimal chargeableWeightKg) {
        this.chargeableWeightKg = chargeableWeightKg;
    }

    public BigDecimal getDeclaredValueCustoms() {
        return declaredValueCustoms;
    }

    public void setDeclaredValueCustoms(BigDecimal declaredValueCustoms) {
        this.declaredValueCustoms = declaredValueCustoms;
    }

    public String getNatureOfGoods() {
        return natureOfGoods;
    }

    public void setNatureOfGoods(String natureOfGoods) {
        this.natureOfGoods = natureOfGoods;
    }

    public SpecialHandlingCode getSpecialHandlingCode() {
        return specialHandlingCode;
    }

    public void setSpecialHandlingCode(SpecialHandlingCode specialHandlingCode) {
        this.specialHandlingCode = specialHandlingCode;
    }

    public String getSpecialHandlingDescription() {
        return specialHandlingDescription;
    }

    public void setSpecialHandlingDescription(String specialHandlingDescription) {
        this.specialHandlingDescription = specialHandlingDescription;
    }

    public AwbStatus getAwbStatus() {
        return awbStatus;
    }

    public void setAwbStatus(AwbStatus awbStatus) {
        this.awbStatus = awbStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
