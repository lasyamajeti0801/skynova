package com.airline.navigation.dto;

import java.math.BigDecimal;

public class NavigationProcedureWaypointDto {

    private Long id;
    private int sequenceNumber;
    private String fixIdentifier;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer altitudeConstraintFeet;
    private Integer speedLimitKnots;
    private boolean isFlyoverFix;

    public NavigationProcedureWaypointDto() {
    }

    public NavigationProcedureWaypointDto(Long id, int sequenceNumber, String fixIdentifier,
                                         BigDecimal latitude, BigDecimal longitude,
                                         Integer altitudeConstraintFeet, Integer speedLimitKnots,
                                         boolean isFlyoverFix) {
        this.id = id;
        this.sequenceNumber = sequenceNumber;
        this.fixIdentifier = fixIdentifier;
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitudeConstraintFeet = altitudeConstraintFeet;
        this.speedLimitKnots = speedLimitKnots;
        this.isFlyoverFix = isFlyoverFix;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getFixIdentifier() {
        return fixIdentifier;
    }

    public void setFixIdentifier(String fixIdentifier) {
        this.fixIdentifier = fixIdentifier;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public Integer getAltitudeConstraintFeet() {
        return altitudeConstraintFeet;
    }

    public void setAltitudeConstraintFeet(Integer altitudeConstraintFeet) {
        this.altitudeConstraintFeet = altitudeConstraintFeet;
    }

    public Integer getSpeedLimitKnots() {
        return speedLimitKnots;
    }

    public void setSpeedLimitKnots(Integer speedLimitKnots) {
        this.speedLimitKnots = speedLimitKnots;
    }

    public boolean isFlyoverFix() {
        return isFlyoverFix;
    }

    public void setFlyoverFix(boolean flyoverFix) {
        isFlyoverFix = flyoverFix;
    }
}
