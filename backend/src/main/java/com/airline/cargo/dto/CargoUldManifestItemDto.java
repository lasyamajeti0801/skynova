package com.airline.cargo.dto;

import java.math.BigDecimal;

public class CargoUldManifestItemDto {

    private Long id;
    private Long uldId;
    private String uldCode;
    private Long awbId;
    private String awbNumber;
    private String shipperName;
    private String consigneeName;
    private int loadedPieces;
    private BigDecimal loadedWeightKg;
    private String compartmentPosition;

    public CargoUldManifestItemDto() {
    }

    public CargoUldManifestItemDto(Long id, Long uldId, String uldCode,
                                   Long awbId, String awbNumber, String shipperName,
                                   String consigneeName, int loadedPieces,
                                   BigDecimal loadedWeightKg, String compartmentPosition) {
        this.id = id;
        this.uldId = uldId;
        this.uldCode = uldCode;
        this.awbId = awbId;
        this.awbNumber = awbNumber;
        this.shipperName = shipperName;
        this.consigneeName = consigneeName;
        this.loadedPieces = loadedPieces;
        this.loadedWeightKg = loadedWeightKg;
        this.compartmentPosition = compartmentPosition;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUldId() {
        return uldId;
    }

    public void setUldId(Long uldId) {
        this.uldId = uldId;
    }

    public String getUldCode() {
        return uldCode;
    }

    public void setUldCode(String uldCode) {
        this.uldCode = uldCode;
    }

    public Long getAwbId() {
        return awbId;
    }

    public void setAwbId(Long awbId) {
        this.awbId = awbId;
    }

    public String getAwbNumber() {
        return awbNumber;
    }

    public void setAwbNumber(String awbNumber) {
        this.awbNumber = awbNumber;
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

    public int getLoadedPieces() {
        return loadedPieces;
    }

    public void setLoadedPieces(int loadedPieces) {
        this.loadedPieces = loadedPieces;
    }

    public BigDecimal getLoadedWeightKg() {
        return loadedWeightKg;
    }

    public void setLoadedWeightKg(BigDecimal loadedWeightKg) {
        this.loadedWeightKg = loadedWeightKg;
    }

    public String getCompartmentPosition() {
        return compartmentPosition;
    }

    public void setCompartmentPosition(String compartmentPosition) {
        this.compartmentPosition = compartmentPosition;
    }
}
