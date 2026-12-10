package com.airline.dispatch.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.dispatch.enums.FlightCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "aviation_weather_reports")
public class AviationWeatherReport extends BaseEntity {

    @Column(name = "airport_iata", nullable = false, length = 5)
    private String airportIata;

    @Column(name = "report_type", nullable = false, length = 10)
    private String reportType = "METAR";

    @Column(name = "raw_text", nullable = false, columnDefinition = "TEXT")
    private String rawText;

    @Enumerated(EnumType.STRING)
    @Column(name = "flight_category", nullable = false, length = 10)
    private FlightCategory flightCategory = FlightCategory.VFR;

    @Column(name = "wind_direction_degrees")
    private Integer windDirectionDegrees;

    @Column(name = "wind_speed_knots")
    private Integer windSpeedKnots;

    @Column(name = "wind_gust_knots")
    private Integer windGustKnots;

    @Column(name = "visibility_statute_miles", precision = 4, scale = 1)
    private BigDecimal visibilityStatuteMiles;

    @Column(name = "altimeter_hpa", precision = 6, scale = 2)
    private BigDecimal altimeterHpa;

    @Column(name = "temperature_c")
    private Integer temperatureC;

    @Column(name = "dewpoint_c")
    private Integer dewpointC;

    @Column(name = "observation_time", nullable = false)
    private Instant observationTime = Instant.now();

    public AviationWeatherReport() {
    }

    public AviationWeatherReport(String airportIata, String reportType, String rawText,
                                FlightCategory flightCategory, Integer windDirectionDegrees,
                                Integer windSpeedKnots, Integer windGustKnots,
                                BigDecimal visibilityStatuteMiles, BigDecimal altimeterHpa,
                                Integer temperatureC, Integer dewpointC, Instant observationTime) {
        this.airportIata = airportIata;
        this.reportType = reportType;
        this.rawText = rawText;
        this.flightCategory = flightCategory;
        this.windDirectionDegrees = windDirectionDegrees;
        this.windSpeedKnots = windSpeedKnots;
        this.windGustKnots = windGustKnots;
        this.visibilityStatuteMiles = visibilityStatuteMiles;
        this.altimeterHpa = altimeterHpa;
        this.temperatureC = temperatureC;
        this.dewpointC = dewpointC;
        this.observationTime = observationTime != null ? observationTime : Instant.now();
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
