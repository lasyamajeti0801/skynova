package com.airline.cargo.dto;

import com.airline.cargo.enums.SpecialHandlingCode;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreateAirWaybillRequest {

    private Long flightId;

    @NotNull(message = "Origin airport ID is required")
    private Long originAirportId;

    @NotNull(message = "Destination airport ID is required")
    private Long destinationAirportId;

    @NotBlank(message = "Shipper name is required")
    private String shipperName;

    @NotBlank(message = "Consignee name is required")
    private String consigneeName;

    @Min(value = 1, message = "Pieces count must be at least 1")
    private int piecesCount = 1;

    @NotNull(message = "Gross weight in kg is required")
    private BigDecimal grossWeightKg;

    @NotNull(message = "Chargeable weight in kg is required")
    private BigDecimal chargeableWeightKg;

    private BigDecimal declaredValueCustoms;

    @NotBlank(message = "Nature of goods description is required")
    private String natureOfGoods;

    private SpecialHandlingCode specialHandlingCode = SpecialHandlingCode.GEN;

    public CreateAirWaybillRequest() {
    }

    public CreateAirWaybillRequest(Long flightId, Long originAirportId, Long destinationAirportId,
                                  String shipperName, String consigneeName, int piecesCount,
                                  BigDecimal grossWeightKg, BigDecimal chargeableWeightKg,
                                  BigDecimal declaredValueCustoms, String natureOfGoods,
                                  SpecialHandlingCode specialHandlingCode) {
        this.flightId = flightId;
        this.originAirportId = originAirportId;
        this.destinationAirportId = destinationAirportId;
        this.shipperName = shipperName;
        this.consigneeName = consigneeName;
        this.piecesCount = piecesCount;
        this.grossWeightKg = grossWeightKg;
        this.chargeableWeightKg = chargeableWeightKg;
        this.declaredValueCustoms = declaredValueCustoms;
        this.natureOfGoods = natureOfGoods;
        this.specialHandlingCode = specialHandlingCode != null ? specialHandlingCode : SpecialHandlingCode.GEN;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public Long getOriginAirportId() {
        return originAirportId;
    }

    public void setOriginAirportId(Long originAirportId) {
        this.originAirportId = originAirportId;
    }

    public Long getDestinationAirportId() {
        return destinationAirportId;
    }

    public void setDestinationAirportId(Long destinationAirportId) {
        this.destinationAirportId = destinationAirportId;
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
}
