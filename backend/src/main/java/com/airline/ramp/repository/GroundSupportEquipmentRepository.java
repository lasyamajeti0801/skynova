package com.airline.ramp.repository;

import com.airline.ramp.entity.GroundSupportEquipment;
import com.airline.ramp.enums.GseTelematicsStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroundSupportEquipmentRepository extends JpaRepository<GroundSupportEquipment, Long> {

    Optional<GroundSupportEquipment> findByGseCode(String gseCode);

    List<GroundSupportEquipment> findByAirportId(Long airportId);

    List<GroundSupportEquipment> findByAirportIdAndTelematicsStatus(Long airportId, GseTelematicsStatus status);
}
