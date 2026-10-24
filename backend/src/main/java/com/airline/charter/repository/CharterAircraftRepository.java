package com.airline.charter.repository;

import com.airline.charter.entity.CharterAircraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharterAircraftRepository extends JpaRepository<CharterAircraft, Long> {

    Optional<CharterAircraft> findByTailNumber(String tailNumber);

    List<CharterAircraft> findByIsAvailableTrue();

    List<CharterAircraft> findByHomeBaseAirportIdAndIsAvailableTrue(Long airportId);
}
