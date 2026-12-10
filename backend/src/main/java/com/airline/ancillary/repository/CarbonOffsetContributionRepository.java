package com.airline.ancillary.repository;

import com.airline.ancillary.entity.CarbonOffsetContribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarbonOffsetContributionRepository extends JpaRepository<CarbonOffsetContribution, Long> {

    List<CarbonOffsetContribution> findByBookingId(Long bookingId);

    Optional<CarbonOffsetContribution> findByCertificateNumber(String certificateNumber);
}
