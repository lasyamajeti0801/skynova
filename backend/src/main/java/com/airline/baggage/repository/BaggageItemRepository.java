package com.airline.baggage.repository;

import com.airline.baggage.entity.BaggageItem;
import com.airline.baggage.enums.CargoCompartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BaggageItemRepository extends JpaRepository<BaggageItem, Long> {

    Optional<BaggageItem> findByTagNumber(String tagNumber);

    Optional<BaggageItem> findByRfidEpc(String rfidEpc);

    List<BaggageItem> findByFlightId(Long flightId);

    List<BaggageItem> findByPassengerId(Long passengerId);

    @Query("SELECT b FROM BaggageItem b WHERE b.passenger.booking.pnr = :pnr")
    List<BaggageItem> findByBookingPnr(@Param("pnr") String pnr);

    @Query("SELECT COALESCE(SUM(b.weightKg), 0) FROM BaggageItem b WHERE b.flight.id = :flightId")
    BigDecimal sumWeightByFlightId(@Param("flightId") Long flightId);

    @Query("SELECT COALESCE(SUM(b.weightKg), 0) FROM BaggageItem b WHERE b.flight.id = :flightId AND b.cargoCompartment = :compartment")
    BigDecimal sumWeightByFlightIdAndCargoCompartment(
            @Param("flightId") Long flightId,
            @Param("compartment") CargoCompartment compartment);
}
