package com.airline.cargo.repository;

import com.airline.cargo.entity.AirWaybill;
import com.airline.cargo.enums.AwbStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AirWaybillRepository extends JpaRepository<AirWaybill, Long> {

    Optional<AirWaybill> findByAwbNumber(String awbNumber);

    List<AirWaybill> findByFlightId(Long flightId);

    List<AirWaybill> findByAwbStatus(AwbStatus status);
}
