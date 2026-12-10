package com.airline.payment.repository;

import com.airline.aircraft.enums.CabinClass;
import com.airline.payment.entity.FareRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FareRuleRepository extends JpaRepository<FareRule, Long> {

    Optional<FareRule> findByAirlineIdAndRouteIdAndCabinClassAndActiveTrue(
            Long airlineId, Long routeId, CabinClass cabinClass);

    Optional<FareRule> findFirstByAirlineIdAndCabinClassAndActiveTrue(
            Long airlineId, CabinClass cabinClass);
}
