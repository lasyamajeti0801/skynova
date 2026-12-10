package com.airline.feedback.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SubmitReviewRequest {

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotBlank(message = "Passenger name is required")
    private String passengerName;

    @NotNull(message = "Overall rating is required")
    @Min(value = 1, message = "Rating must be at least 1 star")
    @Max(value = 5, message = "Rating cannot exceed 5 stars")
    private Integer overallRating;

    @NotNull(message = "Cleanliness rating is required")
    @Min(1) @Max(5)
    private Integer cleanlinessRating;

    @NotNull(message = "Crew service rating is required")
    @Min(1) @Max(5)
    private Integer crewServiceRating;

    @NotNull(message = "Punctuality rating is required")
    @Min(1) @Max(5)
    private Integer punctualityRating;

    @NotNull(message = "Catering rating is required")
    @Min(1) @Max(5)
    private Integer cateringRating;

    @NotNull(message = "NPS score is required (0-10)")
    @Min(value = 0, message = "NPS score cannot be negative")
    @Max(value = 10, message = "NPS score cannot exceed 10")
    private Integer npsScore;

    private String reviewTitle;
    private String comment;

    public SubmitReviewRequest() {
    }

    public SubmitReviewRequest(Long bookingId, Long flightId, String passengerName,
                               Integer overallRating, Integer cleanlinessRating,
                               Integer crewServiceRating, Integer punctualityRating,
                               Integer cateringRating, Integer npsScore,
                               String reviewTitle, String comment) {
        this.bookingId = bookingId;
        this.flightId = flightId;
        this.passengerName = passengerName;
        this.overallRating = overallRating;
        this.cleanlinessRating = cleanlinessRating;
        this.crewServiceRating = crewServiceRating;
        this.punctualityRating = punctualityRating;
        this.cateringRating = cateringRating;
        this.npsScore = npsScore;
        this.reviewTitle = reviewTitle;
        this.comment = comment;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public Integer getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Integer overallRating) {
        this.overallRating = overallRating;
    }

    public Integer getCleanlinessRating() {
        return cleanlinessRating;
    }

    public void setCleanlinessRating(Integer cleanlinessRating) {
        this.cleanlinessRating = cleanlinessRating;
    }

    public Integer getCrewServiceRating() {
        return crewServiceRating;
    }

    public void setCrewServiceRating(Integer crewServiceRating) {
        this.crewServiceRating = crewServiceRating;
    }

    public Integer getPunctualityRating() {
        return punctualityRating;
    }

    public void setPunctualityRating(Integer punctualityRating) {
        this.punctualityRating = punctualityRating;
    }

    public Integer getCateringRating() {
        return cateringRating;
    }

    public void setCateringRating(Integer cateringRating) {
        this.cateringRating = cateringRating;
    }

    public Integer getNpsScore() {
        return npsScore;
    }

    public void setNpsScore(Integer npsScore) {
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
}
