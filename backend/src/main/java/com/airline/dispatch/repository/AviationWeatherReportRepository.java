package com.airline.dispatch.repository;

import com.airline.dispatch.entity.AviationWeatherReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AviationWeatherReportRepository extends JpaRepository<AviationWeatherReport, Long> {

    List<AviationWeatherReport> findByAirportIataOrderByObservationTimeDesc(String airportIata);

    Optional<AviationWeatherReport> findFirstByAirportIataOrderByObservationTimeDesc(String airportIata);
}
