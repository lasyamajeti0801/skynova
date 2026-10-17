package com.airline.dispatch.dto;

import com.airline.dispatch.enums.FlightCategory;

import java.math.BigDecimal;
import java.time.Instant;

public class AviationWeatherReportDto {

    private Long id;
    private String airportIata;
    private String reportType;
    private String rawText;
    private FlightCategory flightCategory;
    private String flightCategoryDescription;
    private Integer windDirectionDegrees;
    private Integer windSpeedKnots;
    private Integer windGustKnots;
    private BigDecimal visibilityStatuteMiles;
    private BigDecimal altimeterHpa;
    private Integer temperatureC;
    private Integer dewpointC;
    private Instant observationTime;

    public AviationWeatherReportDto() {
    }

    public AviationWeatherReportDto(Long id, String airportIata, String reportType,
                                   String rawText, FlightCategory flightCategory,
                                   String flightCategoryDescription, Integer windDirectionDegrees,
                                   Integer windSpeedKnots, Integer windGustKnots,
                                   BigDecimal visibilityStatuteMiles, BigDecimal altimeterHpa,
                                   Integer temperatureC, Integer dewpointC, Instant observationTime) {
        this.id = id;
        this.airportIata = airportIata;
        this.reportType = reportType;
        this.rawText = rawText;
        this.flightCategory = flightCategory;
        this.flightCategoryDescription = flightCategoryDescription;
        this.windDirectionDegrees = windDirectionDegrees;
        this.windSpeedKnots = windSpeedKnots;
        this.windGustKnots = windGustKnots;
        this.visibilityStatuteMiles = visibilityStatuteMiles;
        this.altimeterHpa = altimeterHpa;
        this.temperatureC = temperatureC;
        this.dewpointC = dewpointC;
        this.observationTime = observationTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAirportIata() {
        return airportIata;
    }

    public void setAirportIata(String airportIata) {
        this.airportIata = airportIata;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
    }

    public FlightCategory getFlightCategory() {
        return flightCategory;
    }

    public void setFlightCategory(FlightCategory flightCategory) {
        this.flightCategory = flightCategory;
    }

    public String getFlightCategoryDescription() {
        return flightCategoryDescription;
    }

    public void setFlightCategoryDescription(String flightCategoryDescription) {
        this.flightCategoryDescription = flightCategoryDescription;
    }

    public Integer getWindDirectionDegrees() {
        return windDirectionDegrees;
    }

    public void setWindDirectionDegrees(Integer windDirectionDegrees) {
        this.windDirectionDegrees = windDirectionDegrees;
    }

    public Integer getWindSpeedKnots() {
        return windSpeedKnots;
    }

    public void setWindSpeedKnots(Integer windSpeedKnots) {
        this.windSpeedKnots = windSpeedKnots;
    }

    public Integer getWindGustKnots() {
        return windGustKnots;
    }

    public void setWindGustKnots(Integer windGustKnots) {
        this.windGustKnots = windGustKnots;
    }

    public BigDecimal getVisibilityStatuteMiles() {
        return visibilityStatuteMiles;
    }

    public void setVisibilityStatuteMiles(BigDecimal visibilityStatuteMiles) {
        this.visibilityStatuteMiles = visibilityStatuteMiles;
    }

    public BigDecimal getAltimeterHpa() {
        return altimeterHpa;
    }

    public void setAltimeterHpa(BigDecimal altimeterHpa) {
        this.altimeterHpa = altimeterHpa;
    }

    public Integer getTemperatureC() {
        return temperatureC;
    }

    public void setTemperatureC(Integer temperatureC) {
        this.temperatureC = temperatureC;
    }

    public Integer getDewpointC() {
        return dewpointC;
    }

    public void setDewpointC(Integer dewpointC) {
        this.dewpointC = dewpointC;
    }

    public Instant getObservationTime() {
        return observationTime;
    }

    public void setObservationTime(Instant observationTime) {
        this.observationTime = observationTime;
    }
}
