package com.airline.feedback.dto;

import java.math.BigDecimal;

public class FlightRatingSummaryDto {

    private Long flightId;
    private String flightNumber;
    private long totalReviews;
    private BigDecimal averageOverallRating;
    private BigDecimal averageCleanliness;
    private BigDecimal averageCrewService;
    private BigDecimal averagePunctuality;
    private BigDecimal averageCatering;

    public FlightRatingSummaryDto() {
    }

    public FlightRatingSummaryDto(Long flightId, String flightNumber, long totalReviews,
                                  BigDecimal averageOverallRating, BigDecimal averageCleanliness,
                                  BigDecimal averageCrewService, BigDecimal averagePunctuality,
                                  BigDecimal averageCatering) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.totalReviews = totalReviews;
        this.averageOverallRating = averageOverallRating;
        this.averageCleanliness = averageCleanliness;
        this.averageCrewService = averageCrewService;
        this.averagePunctuality = averagePunctuality;
        this.averageCatering = averageCatering;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public BigDecimal getAverageOverallRating() {
        return averageOverallRating;
    }

    public void setAverageOverallRating(BigDecimal averageOverallRating) {
        this.averageOverallRating = averageOverallRating;
    }

    public BigDecimal getAverageCleanliness() {
        return averageCleanliness;
    }

    public void setAverageCleanliness(BigDecimal averageCleanliness) {
        this.averageCleanliness = averageCleanliness;
    }

    public BigDecimal getAverageCrewService() {
        return averageCrewService;
    }

    public void setAverageCrewService(BigDecimal averageCrewService) {
        this.averageCrewService = averageCrewService;
    }

    public BigDecimal getAveragePunctuality() {
        return averagePunctuality;
    }

    public void setAveragePunctuality(BigDecimal averagePunctuality) {
        this.averagePunctuality = averagePunctuality;
    }

    public BigDecimal getAverageCatering() {
        return averageCatering;
    }

    public void setAverageCatering(BigDecimal averageCatering) {
        this.averageCatering = averageCatering;
    }
}
