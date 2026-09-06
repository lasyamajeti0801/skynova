package com.airline.airline.dto;

import com.airline.airline.enums.AirlineStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateAirlineRequest {

    @NotBlank(message = "Airline name is required")
    @Size(max = 100, message = "Airline name cannot exceed 100 characters")
    private String name;

    @NotBlank(message = "IATA code is required")
    @Pattern(regexp = "^[A-Z0-9]{2}$", message = "IATA code must be 2 characters (e.g. SF)")
    private String iataCode;

    @NotBlank(message = "ICAO code is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "ICAO code must be 3 letters (e.g. SKF)")
    private String icaoCode;

    private String callsign;

    @NotBlank(message = "Country is required")
    private String country;

    private String logoUrl;

    public CreateAirlineRequest() {
    }

    public CreateAirlineRequest(String name, String iataCode, String icaoCode, String callsign, String country, String logoUrl) {
        this.name = name;
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.callsign = callsign;
        this.country = country;
        this.logoUrl = logoUrl;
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
}
