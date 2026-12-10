package com.airline.feedback.dto;

import java.time.Instant;

public class CustomerReviewDto {

    private Long id;
    private Long bookingId;
    private String pnr;
    private Long flightId;
    private String flightNumber;
    private Long userId;
    private String passengerName;
    private int overallRating;
    private int cleanlinessRating;
    private int crewServiceRating;
    private int punctualityRating;
    private int cateringRating;
    private int npsScore;
    private String reviewTitle;
    private String comment;
    private boolean verifiedFlight;
    private Instant createdAt;

    public CustomerReviewDto() {
    }

    public CustomerReviewDto(Long id, Long bookingId, String pnr, Long flightId, String flightNumber,
                             Long userId, String passengerName, int overallRating, int cleanlinessRating,
                             int crewServiceRating, int punctualityRating, int cateringRating,
                             int npsScore, String reviewTitle, String comment, boolean verifiedFlight,
                             Instant createdAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.pnr = pnr;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.userId = userId;
        this.passengerName = passengerName;
        this.overallRating = overallRating;
        this.cleanlinessRating = cleanlinessRating;
        this.crewServiceRating = crewServiceRating;
        this.punctualityRating = punctualityRating;
        this.cateringRating = cateringRating;
        this.npsScore = npsScore;
        this.reviewTitle = reviewTitle;
        this.comment = comment;
        this.verifiedFlight = verifiedFlight;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public int getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(int overallRating) {
        this.overallRating = overallRating;
    }

    public int getCleanlinessRating() {
        return cleanlinessRating;
    }

    public void setCleanlinessRating(int cleanlinessRating) {
        this.cleanlinessRating = cleanlinessRating;
    }

    public int getCrewServiceRating() {
        return crewServiceRating;
    }

    public void setCrewServiceRating(int crewServiceRating) {
        this.crewServiceRating = crewServiceRating;
    }

    public int getPunctualityRating() {
        return punctualityRating;
    }

    public void setPunctualityRating(int punctualityRating) {
        this.punctualityRating = punctualityRating;
    }

    public int getCateringRating() {
        return cateringRating;
    }

    public void setCateringRating(int cateringRating) {
        this.cateringRating = cateringRating;
    }

    public int getNpsScore() {
        return npsScore;
    }

    public void setNpsScore(int npsScore) {
        this.npsScore = npsScore;
    }

    public String getReviewTitle() {
        return reviewTitle;
    }

    public void setReviewTitle(String reviewTitle) {
        this.reviewTitle = reviewTitle;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isVerifiedFlight() {
        return verifiedFlight;
    }

    public void setVerifiedFlight(boolean verifiedFlight) {
        this.verifiedFlight = verifiedFlight;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
