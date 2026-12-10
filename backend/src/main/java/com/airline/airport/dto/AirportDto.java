package com.airline.airport.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Data Transfer Object representing airport facility information.
 */
public class AirportDto {

    private Long id;
    private String name;
    private String iataCode;
    private String icaoCode;
    private String city;
    private String country;
    private String timezone;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String status;
    private int terminalCount;
    private int runwayCount;
    private Instant createdAt;

    public AirportDto() {
    }

    public AirportDto(Long id, String name, String iataCode, String icaoCode, String city,
                      String country, String timezone, BigDecimal latitude, BigDecimal longitude,
                      String status, int terminalCount, int runwayCount, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.city = city;
        this.country = country;
        this.timezone = timezone;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.terminalCount = terminalCount;
        this.runwayCount = runwayCount;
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

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTerminalCount() {
        return terminalCount;
    }

    public void setTerminalCount(int terminalCount) {
        this.terminalCount = terminalCount;
    }

    public int getRunwayCount() {
        return runwayCount;
    }

    public void setRunwayCount(int runwayCount) {
        this.runwayCount = runwayCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
