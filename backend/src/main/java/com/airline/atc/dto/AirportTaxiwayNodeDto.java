package com.airline.atc.dto;

import com.airline.atc.enums.TaxiwayNodeType;

import java.math.BigDecimal;

public class AirportTaxiwayNodeDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String nodeIdentifier;
    private TaxiwayNodeType nodeType;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String connectedNodeIds;
    private BigDecimal maxWingspanMeters;

    public AirportTaxiwayNodeDto() {
    }

    public AirportTaxiwayNodeDto(Long id, Long airportId, String airportIata,
                                String nodeIdentifier, TaxiwayNodeType nodeType,
                                BigDecimal latitude, BigDecimal longitude,
                                String connectedNodeIds, BigDecimal maxWingspanMeters) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.nodeIdentifier = nodeIdentifier;
        this.nodeType = nodeType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.connectedNodeIds = connectedNodeIds;
        this.maxWingspanMeters = maxWingspanMeters;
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

    public TaxiwayNodeType getNodeType() {
        return nodeType;
    }

    public void setNodeType(TaxiwayNodeType nodeType) {
        this.nodeType = nodeType;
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

    public String getConnectedNodeIds() {
        return connectedNodeIds;
    }

    public void setConnectedNodeIds(String connectedNodeIds) {
        this.connectedNodeIds = connectedNodeIds;
    }

    public BigDecimal getMaxWingspanMeters() {
        return maxWingspanMeters;
    }

    public void setMaxWingspanMeters(BigDecimal maxWingspanMeters) {
        this.maxWingspanMeters = maxWingspanMeters;
    }
}
