package com.airline.dispatch.repository;

import com.airline.dispatch.entity.NotamAdvisory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotamAdvisoryRepository extends JpaRepository<NotamAdvisory, Long> {

    List<NotamAdvisory> findByAirportIataOrderByEffectiveFromDesc(String airportIata);

    Optional<NotamAdvisory> findByNotamKey(String notamKey);
}
