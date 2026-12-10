package com.airline.retail.repository;

import com.airline.retail.entity.LoungeAccessPass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoungeAccessPassRepository extends JpaRepository<LoungeAccessPass, Long> {

    List<LoungeAccessPass> findByBookingId(Long bookingId);

    Optional<LoungeAccessPass> findByPassNumber(String passNumber);
}
