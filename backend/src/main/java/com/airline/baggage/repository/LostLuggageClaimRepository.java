package com.airline.baggage.repository;

import com.airline.baggage.entity.LostLuggageClaim;
import com.airline.baggage.enums.PirClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LostLuggageClaimRepository extends JpaRepository<LostLuggageClaim, Long> {

    Optional<LostLuggageClaim> findByPirReference(String pirReference);

    List<LostLuggageClaim> findByBookingId(Long bookingId);

    List<LostLuggageClaim> findByPassengerId(Long passengerId);

    List<LostLuggageClaim> findByClaimStatus(PirClaimStatus claimStatus);
}
