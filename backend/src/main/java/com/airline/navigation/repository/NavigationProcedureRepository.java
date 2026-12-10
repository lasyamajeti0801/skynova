package com.airline.navigation.repository;

import com.airline.navigation.entity.NavigationProcedure;
import com.airline.navigation.enums.NavigationProcedureType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NavigationProcedureRepository extends JpaRepository<NavigationProcedure, Long> {

    List<NavigationProcedure> findByAirportId(Long airportId);

    List<NavigationProcedure> findByAirportIdAndProcedureType(Long airportId, NavigationProcedureType type);

    Optional<NavigationProcedure> findByAirportIdAndProcedureNameAndProcedureType(
            Long airportId, String procedureName, NavigationProcedureType type);
}
