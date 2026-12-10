package com.airline.brs.repository;

import com.airline.brs.entity.BaggageTrackingScanEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BaggageTrackingScanEventRepository extends JpaRepository<BaggageTrackingScanEvent, Long> {

    List<BaggageTrackingScanEvent> findByBaggageIdOrderByScanTimestampAsc(Long baggageId);
}
