package com.airline.aircraft.repository;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.enums.AircraftStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Aircraft fleet units.
 */
@Repository
public interface AircraftRepository extends JpaRepository<Aircraft, Long> {

    Optional<Aircraft> findByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    List<Aircraft> findByAirlineId(Long airlineId);

    List<Aircraft> findByAirlineIdAndStatus(Long airlineId, AircraftStatus status);

    Page<Aircraft> findByStatus(AircraftStatus status, Pageable pageable);

    @Query("SELECT a FROM Aircraft a WHERE a.airline.id = :airlineId AND " +
           "(LOWER(a.registrationNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.model.modelName) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Aircraft> searchByAirline(@Param("airlineId") Long airlineId, @Param("query") String query, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Aircraft a WHERE a.airline.id = :airlineId AND a.status = :status")
    long countByAirlineAndStatus(@Param("airlineId") Long airlineId, @Param("status") AircraftStatus status);
}
