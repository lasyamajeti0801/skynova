package com.airline.guidance.dto;

import com.airline.guidance.enums.AerodromeNodeType;

import java.math.BigDecimal;

public class AerodromeSurfaceNodeDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String nodeIdentifier;
    private AerodromeNodeType nodeType;
    private String nodeTypeDescription;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private boolean isCat3StopbarEquipped;
    private boolean isStopbarIlluminated;

    public AerodromeSurfaceNodeDto() {
    }

    public AerodromeSurfaceNodeDto(Long id, Long airportId, String airportIata,
                                  String nodeIdentifier, AerodromeNodeType nodeType,
                                  String nodeTypeDescription, BigDecimal latitude,
                                  BigDecimal longitude, boolean isCat3StopbarEquipped,
                                  boolean isStopbarIlluminated) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.nodeIdentifier = nodeIdentifier;
        this.nodeType = nodeType;
        this.nodeTypeDescription = nodeTypeDescription;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isCat3StopbarEquipped = isCat3StopbarEquipped;
        this.isStopbarIlluminated = isStopbarIlluminated;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAirportId() {
        return airportId;
    }

    public void setAirportId(Long airportId) {
        this.airportId = airportId;
    }

    public String getAirportIata() {
        return airportIata;
    }

    public void setAirportIata(String airportIata) {
        this.airportIata = airportIata;
    }

    public String getNodeIdentifier() {
        return nodeIdentifier;
    }

    public void setNodeIdentifier(String nodeIdentifier) {
        this.nodeIdentifier = nodeIdentifier;
    }

    public AerodromeNodeType getNodeType() {
        return nodeType;
    }

    public void setNodeType(AerodromeNodeType nodeType) {
        this.nodeType = nodeType;
    }

    public String getNodeTypeDescription() {
        return nodeTypeDescription;
    }

    public void setNodeTypeDescription(String nodeTypeDescription) {
        this.nodeTypeDescription = nodeTypeDescription;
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

    public boolean isCat3StopbarEquipped() {
        return isCat3StopbarEquipped;
    }

    public void setCat3StopbarEquipped(boolean cat3StopbarEquipped) {
        isCat3StopbarEquipped = cat3StopbarEquipped;
    }

    public boolean isStopbarIlluminated() {
        return isStopbarIlluminated;
    }

    public void setStopbarIlluminated(boolean stopbarIlluminated) {
        isStopbarIlluminated = stopbarIlluminated;
    }
}
