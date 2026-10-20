package com.airline.cargo.repository;

import com.airline.cargo.entity.UnitLoadDevice;
import com.airline.cargo.enums.UldServiceability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UnitLoadDeviceRepository extends JpaRepository<UnitLoadDevice, Long> {

    Optional<UnitLoadDevice> findByUldCode(String uldCode);

    List<UnitLoadDevice> findByCurrentAirportId(Long airportId);

    List<UnitLoadDevice> findByServiceabilityStatus(UldServiceability status);
}
