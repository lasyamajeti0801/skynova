package com.airline.cargo.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import com.airline.cargo.enums.AwbStatus;
import com.airline.cargo.enums.SpecialHandlingCode;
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

@Entity
@Table(name = "air_waybills")
public class AirWaybill extends BaseEntity {

    @Column(name = "awb_number", nullable = false, unique = true, length = 12)
    private String awbNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id")
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "origin_airport_id", nullable = false)
    private Airport originAirport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_airport_id", nullable = false)
    private Airport destinationAirport;

    @Column(name = "shipper_name", nullable = false, length = 150)
    private String shipperName;

    @Column(name = "consignee_name", nullable = false, length = 150)
    private String consigneeName;

    @Column(name = "pieces_count", nullable = false)
    private int piecesCount = 1;

    @Column(name = "gross_weight_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal grossWeightKg;

    @Column(name = "chargeable_weight_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal chargeableWeightKg;

    @Column(name = "declared_value_customs", precision = 12, scale = 2)
    private BigDecimal declaredValueCustoms;

    @Column(name = "nature_of_goods", nullable = false, length = 255)
    private String natureOfGoods;

    @Enumerated(EnumType.STRING)
    @Column(name = "special_handling_code", length = 50)
    private SpecialHandlingCode specialHandlingCode = SpecialHandlingCode.GEN;

    @Enumerated(EnumType.STRING)
    @Column(name = "awb_status", nullable = false, length = 30)
    private AwbStatus awbStatus = AwbStatus.BOOKED;

    public AirWaybill() {
    }

    public AirWaybill(String awbNumber, Flight flight, Airport originAirport, Airport destinationAirport,
                      String shipperName, String consigneeName, int piecesCount,
                      BigDecimal grossWeightKg, BigDecimal chargeableWeightKg,
                      BigDecimal declaredValueCustoms, String natureOfGoods,
                      SpecialHandlingCode specialHandlingCode, AwbStatus awbStatus) {
        this.awbNumber = awbNumber;
        this.flight = flight;
        this.originAirport = originAirport;
        this.destinationAirport = destinationAirport;
        this.shipperName = shipperName;
        this.consigneeName = consigneeName;
        this.piecesCount = piecesCount;
        this.grossWeightKg = grossWeightKg;
        this.chargeableWeightKg = chargeableWeightKg;
        this.declaredValueCustoms = declaredValueCustoms;
        this.natureOfGoods = natureOfGoods;
        this.specialHandlingCode = specialHandlingCode != null ? specialHandlingCode : SpecialHandlingCode.GEN;
        this.awbStatus = awbStatus != null ? awbStatus : AwbStatus.BOOKED;
    }

    public String getAwbNumber() {
        return awbNumber;
    }

    public void setAwbNumber(String awbNumber) {
        this.awbNumber = awbNumber;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public Airport getOriginAirport() {
        return originAirport;
    }

    public void setOriginAirport(Airport originAirport) {
        this.originAirport = originAirport;
    }

    public Airport getDestinationAirport() {
        return destinationAirport;
    }

    public void setDestinationAirport(Airport destinationAirport) {
        this.destinationAirport = destinationAirport;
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

    public AwbStatus getAwbStatus() {
        return awbStatus;
    }

    public void setAwbStatus(AwbStatus awbStatus) {
        this.awbStatus = awbStatus;
    }
}
