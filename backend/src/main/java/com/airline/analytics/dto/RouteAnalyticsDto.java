package com.airline.analytics.dto;

import java.math.BigDecimal;

public class RouteAnalyticsDto {

    private Long routeId;
    private String routeCode;
    private String originIata;
    private String originCity;
    private String destinationIata;
    private String destinationCity;
    private long totalFlights;
    private long totalPassengers;
    private BigDecimal averageLoadFactorPercentage;
    private BigDecimal totalRevenue;

    public RouteAnalyticsDto() {
    }

    public RouteAnalyticsDto(Long routeId, String routeCode, String originIata,
                             String originCity, String destinationIata, String destinationCity,
                             long totalFlights, long totalPassengers,
                             BigDecimal averageLoadFactorPercentage, BigDecimal totalRevenue) {
        this.routeId = routeId;
        this.routeCode = routeCode;
        this.originIata = originIata;
        this.originCity = originCity;
        this.destinationIata = destinationIata;
        this.destinationCity = destinationCity;
        this.totalFlights = totalFlights;
        this.totalPassengers = totalPassengers;
        this.averageLoadFactorPercentage = averageLoadFactorPercentage;
        this.totalRevenue = totalRevenue;
    }

    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public String getRouteCode() {
        return routeCode;
    }

    public void setRouteCode(String routeCode) {
        this.routeCode = routeCode;
    }

    public String getOriginIata() {
        return originIata;
    }

    public void setOriginIata(String originIata) {
        this.originIata = originIata;
    }

    public String getOriginCity() {
        return originCity;
    }

    public void setOriginCity(String originCity) {
        this.originCity = originCity;
    }

    public String getDestinationIata() {
        return destinationIata;
    }

    public void setDestinationIata(String destinationIata) {
        this.destinationIata = destinationIata;
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(String destinationCity) {
        this.destinationCity = destinationCity;
    }

    public long getTotalFlights() {
        return totalFlights;
    }

    public void setTotalFlights(long totalFlights) {
        this.totalFlights = totalFlights;
    }

    public long getTotalPassengers() {
        return totalPassengers;
    }

    public void setTotalPassengers(long totalPassengers) {
        this.totalPassengers = totalPassengers;
    }

    public BigDecimal getAverageLoadFactorPercentage() {
        return averageLoadFactorPercentage;
    }

    public void setAverageLoadFactorPercentage(BigDecimal averageLoadFactorPercentage) {
        this.averageLoadFactorPercentage = averageLoadFactorPercentage;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
