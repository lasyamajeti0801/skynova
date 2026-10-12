package com.airline.ancillary.repository;

import com.airline.ancillary.entity.WifiAccessPass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WifiAccessPassRepository extends JpaRepository<WifiAccessPass, Long> {

    List<WifiAccessPass> findByBookingId(Long bookingId);

    Optional<WifiAccessPass> findByAccessVoucherCode(String accessVoucherCode);
}
