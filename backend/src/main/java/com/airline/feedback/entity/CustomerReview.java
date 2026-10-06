package com.airline.feedback.entity;

import com.airline.booking.entity.Booking;
import com.airline.common.entity.BaseEntity;
import com.airline.flight.entity.Flight;
import com.airline.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "customer_reviews",
        uniqueConstraints = @UniqueConstraint(columnNames = {"booking_id", "flight_id"})
)
public class CustomerReview extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "passenger_name", nullable = false, length = 100)
    private String passengerName;

    @Column(name = "overall_rating", nullable = false)
    private int overallRating; // 1 to 5

    @Column(name = "cleanliness_rating", nullable = false)
    private int cleanlinessRating; // 1 to 5

    @Column(name = "crew_service_rating", nullable = false)
    private int crewServiceRating; // 1 to 5

    @Column(name = "punctuality_rating", nullable = false)
    private int punctualityRating; // 1 to 5

    @Column(name = "catering_rating", nullable = false)
    private int cateringRating; // 1 to 5

    @Column(name = "nps_score", nullable = false)
    private int npsScore; // 0 to 10 Net Promoter Score

    @Column(name = "review_title", length = 150)
    private String reviewTitle;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "verified_flight", nullable = false)
    private boolean verifiedFlight = true;

    public CustomerReview() {
    }

    public CustomerReview(Booking booking, Flight flight, User user, String passengerName,
                          int overallRating, int cleanlinessRating, int crewServiceRating,
                          int punctualityRating, int cateringRating, int npsScore,
                          String reviewTitle, String comment) {
        this.booking = booking;
        this.flight = flight;
        this.user = user;
        this.passengerName = passengerName;
        this.overallRating = overallRating;
        this.cleanlinessRating = cleanlinessRating;
        this.crewServiceRating = crewServiceRating;
        this.punctualityRating = punctualityRating;
        this.cateringRating = cateringRating;
        this.npsScore = npsScore;
        this.reviewTitle = reviewTitle;
        this.comment = comment;
        this.verifiedFlight = true;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
}
