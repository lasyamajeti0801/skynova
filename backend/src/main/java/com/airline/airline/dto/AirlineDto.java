package com.airline.airline.dto;

import com.airline.airline.enums.AirlineStatus;

import java.time.Instant;

public class AirlineDto {

    private Long id;
    private String name;
    private String iataCode;
    private String icaoCode;
    private String callsign;
    private String country;
    private String logoUrl;
    private AirlineStatus status;
    private int fleetSize;
    private int branchCount;
    private Instant createdAt;

    public AirlineDto() {
    }

    public AirlineDto(Long id, String name, String iataCode, String icaoCode, String callsign,
                      String country, String logoUrl, AirlineStatus status, int fleetSize,
                      int branchCount, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.callsign = callsign;
        this.country = country;
        this.logoUrl = logoUrl;
        this.status = status;
        this.fleetSize = fleetSize;
        this.branchCount = branchCount;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIataCode() {
        return iataCode;
    }

    public void setIataCode(String iataCode) {
        this.iataCode = iataCode;
    }

    public String getIcaoCode() {
        return icaoCode;
    }

    public void setIcaoCode(String icaoCode) {
        this.icaoCode = icaoCode;
    }

    public String getCallsign() {
        return callsign;
    }

    public void setCallsign(String callsign) {
        this.callsign = callsign;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public AirlineStatus getStatus() {
        return status;
    }

    public void setStatus(AirlineStatus status) {
        this.status = status;
    }

    public int getFleetSize() {
        return fleetSize;
    }

    public void setFleetSize(int fleetSize) {
        this.fleetSize = fleetSize;
    }

    public int getBranchCount() {
        return branchCount;
    }

    public void setBranchCount(int branchCount) {
        this.branchCount = branchCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
