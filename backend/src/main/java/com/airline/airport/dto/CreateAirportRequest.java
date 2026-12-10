package com.airline.airport.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Data Transfer Object for creating or registering an international/domestic airport.
 */
public class CreateAirportRequest {

    @NotBlank(message = "Airport name is required")
    @Size(max = 120, message = "Airport name cannot exceed 120 characters")
    private String name;

    @NotBlank(message = "IATA code is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "IATA code must be exactly 3 uppercase letters (e.g. JFK)")
    private String iataCode;

    @NotBlank(message = "ICAO code is required")
    @Pattern(regexp = "^[A-Z]{4}$", message = "ICAO code must be exactly 4 uppercase letters (e.g. KJFK)")
    private String icaoCode;

    @NotBlank(message = "City is required")
    @Size(max = 60, message = "City cannot exceed 60 characters")
    private String city;

    @NotBlank(message = "Country is required")
    @Size(max = 60, message = "Country cannot exceed 60 characters")
    private String country;

    @NotBlank(message = "Timezone identifier is required")
    private String timezone;

    private BigDecimal latitude;
    private BigDecimal longitude;

    public CreateAirportRequest() {
    }

    public CreateAirportRequest(String name, String iataCode, String icaoCode, String city,
                                String country, String timezone, BigDecimal latitude, BigDecimal longitude) {
        this.name = name;
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.city = city;
        this.country = country;
        this.timezone = timezone;
        this.latitude = latitude;
        this.longitude = longitude;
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
}
