package com.airline.analytics.dto;

import java.math.BigDecimal;

public class ExecutiveKpiSummaryDto {

    private long totalFlights;
    private long completedFlights;
    private long delayedFlights;
    private long cancelledFlights;
    private BigDecimal onTimePerformancePercentage; // OTP %
    private BigDecimal averageLoadFactorPercentage; // Load factor %
    private BigDecimal totalRevenue;
    private BigDecimal totalRefunds;
    private BigDecimal netRevenue;
    private long totalPassengersCarried;
    private long totalCheckedBaggage;
    private long totalLostBaggageClaims;
    private BigDecimal baggageMishandlingRate; // claims per 1000 bags
    private long totalAircraft;
    private long airworthyAircraft;
    private BigDecimal fleetAvailabilityPercentage;
    private BigDecimal netPromoterScore;

    public ExecutiveKpiSummaryDto() {
    }

    public ExecutiveKpiSummaryDto(long totalFlights, long completedFlights, long delayedFlights,
                                  long cancelledFlights, BigDecimal onTimePerformancePercentage,
                                  BigDecimal averageLoadFactorPercentage, BigDecimal totalRevenue,
                                  BigDecimal totalRefunds, BigDecimal netRevenue,
                                  long totalPassengersCarried, long totalCheckedBaggage,
                                  long totalLostBaggageClaims, BigDecimal baggageMishandlingRate,
                                  long totalAircraft, long airworthyAircraft,
                                  BigDecimal fleetAvailabilityPercentage, BigDecimal netPromoterScore) {
        this.totalFlights = totalFlights;
        this.completedFlights = completedFlights;
        this.delayedFlights = delayedFlights;
        this.cancelledFlights = cancelledFlights;
        this.onTimePerformancePercentage = onTimePerformancePercentage;
        this.averageLoadFactorPercentage = averageLoadFactorPercentage;
        this.totalRevenue = totalRevenue;
        this.totalRefunds = totalRefunds;
        this.netRevenue = netRevenue;
        this.totalPassengersCarried = totalPassengersCarried;
        this.totalCheckedBaggage = totalCheckedBaggage;
        this.totalLostBaggageClaims = totalLostBaggageClaims;
        this.baggageMishandlingRate = baggageMishandlingRate;
        this.totalAircraft = totalAircraft;
        this.airworthyAircraft = airworthyAircraft;
        this.fleetAvailabilityPercentage = fleetAvailabilityPercentage;
        this.netPromoterScore = netPromoterScore;
    }

    public long getTotalFlights() {
        return totalFlights;
    }

    public void setTotalFlights(long totalFlights) {
        this.totalFlights = totalFlights;
    }

    public long getCompletedFlights() {
        return completedFlights;
    }

    public void setCompletedFlights(long completedFlights) {
        this.completedFlights = completedFlights;
    }

    public long getDelayedFlights() {
        return delayedFlights;
    }

    public void setDelayedFlights(long delayedFlights) {
        this.delayedFlights = delayedFlights;
    }

    public long getCancelledFlights() {
        return cancelledFlights;
    }

    public void setCancelledFlights(long cancelledFlights) {
        this.cancelledFlights = cancelledFlights;
    }

    public BigDecimal getOnTimePerformancePercentage() {
        return onTimePerformancePercentage;
    }

    public void setOnTimePerformancePercentage(BigDecimal onTimePerformancePercentage) {
        this.onTimePerformancePercentage = onTimePerformancePercentage;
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

    public BigDecimal getTotalRefunds() {
        return totalRefunds;
    }

    public void setTotalRefunds(BigDecimal totalRefunds) {
        this.totalRefunds = totalRefunds;
    }

    public BigDecimal getNetRevenue() {
        return netRevenue;
    }

    public void setNetRevenue(BigDecimal netRevenue) {
        this.netRevenue = netRevenue;
    }

    public long getTotalPassengersCarried() {
        return totalPassengersCarried;
    }

    public void setTotalPassengersCarried(long totalPassengersCarried) {
        this.totalPassengersCarried = totalPassengersCarried;
    }

    public long getTotalCheckedBaggage() {
        return totalCheckedBaggage;
    }

    public void setTotalCheckedBaggage(long totalCheckedBaggage) {
        this.totalCheckedBaggage = totalCheckedBaggage;
    }

    public long getTotalLostBaggageClaims() {
        return totalLostBaggageClaims;
    }

    public void setTotalLostBaggageClaims(long totalLostBaggageClaims) {
        this.totalLostBaggageClaims = totalLostBaggageClaims;
    }

    public BigDecimal getBaggageMishandlingRate() {
        return baggageMishandlingRate;
    }

    public void setBaggageMishandlingRate(BigDecimal baggageMishandlingRate) {
        this.baggageMishandlingRate = baggageMishandlingRate;
    }

    public long getTotalAircraft() {
        return totalAircraft;
    }

    public void setTotalAircraft(long totalAircraft) {
        this.totalAircraft = totalAircraft;
    }

    public long getAirworthyAircraft() {
        return airworthyAircraft;
    }

    public void setAirworthyAircraft(long airworthyAircraft) {
        this.airworthyAircraft = airworthyAircraft;
    }

    public BigDecimal getFleetAvailabilityPercentage() {
        return fleetAvailabilityPercentage;
    }

    public void setFleetAvailabilityPercentage(BigDecimal fleetAvailabilityPercentage) {
        this.fleetAvailabilityPercentage = fleetAvailabilityPercentage;
    }

    public BigDecimal getNetPromoterScore() {
        return netPromoterScore;
    }

    public void setNetPromoterScore(BigDecimal netPromoterScore) {
        this.netPromoterScore = netPromoterScore;
    }
}
