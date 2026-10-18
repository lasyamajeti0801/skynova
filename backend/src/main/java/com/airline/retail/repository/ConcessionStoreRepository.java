package com.airline.retail.repository;

import com.airline.retail.entity.ConcessionStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConcessionStoreRepository extends JpaRepository<ConcessionStore, Long> {

    List<ConcessionStore> findByAirportIdAndIsActiveTrue(Long airportId);
}
