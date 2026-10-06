package com.airline.feedback.repository;

import com.airline.feedback.entity.CustomerReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerReviewRepository extends JpaRepository<CustomerReview, Long> {

    List<CustomerReview> findByFlightIdOrderByCreatedAtDesc(Long flightId);

    List<CustomerReview> findByBookingId(Long bookingId);

    List<CustomerReview> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<CustomerReview> findByBookingIdAndFlightId(Long bookingId, Long flightId);

    boolean existsByBookingIdAndFlightId(Long bookingId, Long flightId);

    @Query("SELECT AVG(r.overallRating) FROM CustomerReview r WHERE r.flight.id = :flightId")
    Double getAverageOverallRatingByFlight(@Param("flightId") Long flightId);

    @Query("SELECT COUNT(r) FROM CustomerReview r WHERE r.npsScore >= 9")
    long countPromoters();

    @Query("SELECT COUNT(r) FROM CustomerReview r WHERE r.npsScore >= 7 AND r.npsScore <= 8")
    long countPassives();

    @Query("SELECT COUNT(r) FROM CustomerReview r WHERE r.npsScore <= 6")
    long countDetractors();
}
