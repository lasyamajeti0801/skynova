package com.airline.retail.repository;

import com.airline.retail.entity.DutyFreeOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DutyFreeOrderRepository extends JpaRepository<DutyFreeOrder, Long> {

    List<DutyFreeOrder> findByBookingId(Long bookingId);

    Optional<DutyFreeOrder> findByOrderReference(String orderReference);
}
