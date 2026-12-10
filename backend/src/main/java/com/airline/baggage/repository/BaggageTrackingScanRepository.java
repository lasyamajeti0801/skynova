package com.airline.baggage.repository;

import com.airline.baggage.entity.BaggageTrackingScan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BaggageTrackingScanRepository extends JpaRepository<BaggageTrackingScan, Long> {

    List<BaggageTrackingScan> findByBaggageIdOrderByScannedAtDesc(Long baggageId);
}
