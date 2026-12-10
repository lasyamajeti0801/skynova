package com.airline.airport.repository;

import com.airline.airport.entity.Gate;
import com.airline.airport.entity.Terminal;
import com.airline.airport.enums.GateStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Gate entities with status and conflict tracking.
 */
@Repository
public interface GateRepository extends JpaRepository<Gate, Long> {

    List<Gate> findByTerminalId(Long terminalId);

    List<Gate> findByTerminalAirportId(Long airportId);

    List<Gate> findByTerminalAirportIdAndStatus(Long airportId, GateStatus status);

    Optional<Gate> findByTerminalAndGateNumber(Terminal terminal, String gateNumber);

    boolean existsByTerminalAndGateNumber(Terminal terminal, String gateNumber);

    @Query("SELECT COUNT(g) FROM Gate g WHERE g.terminal.airport.id = :airportId AND g.status = :status")
    long countByAirportAndStatus(@Param("airportId") Long airportId, @Param("status") GateStatus status);
}
