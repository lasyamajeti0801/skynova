package com.airline.dispatch.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.dispatch.enums.DispatchStatus;
import com.airline.flight.entity.Flight;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "operational_flight_plans")
public class OperationalFlightPlan extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", unique = true, nullable = false)
    private Flight flight;

    @Column(name = "ofp_number", nullable = false, unique = true, length = 30)
    private String ofpNumber;

    @Column(name = "planned_flight_level", nullable = false, length = 10)
    private String plannedFlightLevel = "FL370";

    @Column(name = "cost_index", nullable = false)
    private int costIndex = 45;

    @Column(name = "trip_fuel_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal tripFuelKg;

    @Column(name = "contingency_fuel_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal contingencyFuelKg;

    @Column(name = "alternate_fuel_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal alternateFuelKg;

    @Column(name = "final_reserve_fuel_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal finalReserveFuelKg;

    @Column(name = "extra_holding_fuel_kg", precision = 10, scale = 2)
    private BigDecimal extraHoldingFuelKg = BigDecimal.ZERO;

    @Column(name = "block_fuel_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal blockFuelKg;

    @Column(name = "alternate_airport_iata", nullable = false, length = 5)
    private String alternateAirportIata = "BOS";

    @Column(name = "etops_rule_minutes")
    private int etopsRuleMinutes = 180;

    @Column(name = "dispatcher_name", nullable = false, length = 50)
    private String dispatcherName;

    @Enumerated(EnumType.STRING)
    @Column(name = "dispatch_status", nullable = false, length = 20)
    private DispatchStatus dispatchStatus = DispatchStatus.FILED;

    @Column(name = "captain_signature", length = 100)
    private String captainSignature;

    @OneToMany(mappedBy = "operationalFlightPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequenceOrder ASC")
    private List<FlightWaypoint> waypoints = new ArrayList<>();

    public OperationalFlightPlan() {
    }

    public OperationalFlightPlan(Flight flight, String ofpNumber, String plannedFlightLevel,
                                 int costIndex, BigDecimal tripFuelKg, BigDecimal contingencyFuelKg,
                                 BigDecimal alternateFuelKg, BigDecimal finalReserveFuelKg,
                                 BigDecimal extraHoldingFuelKg, BigDecimal blockFuelKg,
                                 String alternateAirportIata, int etopsRuleMinutes,
                                 String dispatcherName) {
        this.flight = flight;
        this.ofpNumber = ofpNumber;
        this.plannedFlightLevel = plannedFlightLevel;
        this.costIndex = costIndex;
        this.tripFuelKg = tripFuelKg;
        this.contingencyFuelKg = contingencyFuelKg;
        this.alternateFuelKg = alternateFuelKg;
        this.finalReserveFuelKg = finalReserveFuelKg;
        this.extraHoldingFuelKg = extraHoldingFuelKg != null ? extraHoldingFuelKg : BigDecimal.ZERO;
        this.blockFuelKg = blockFuelKg;
        this.alternateAirportIata = alternateAirportIata != null ? alternateAirportIata : "BOS";
        this.etopsRuleMinutes = etopsRuleMinutes;
        this.dispatcherName = dispatcherName;
        this.dispatchStatus = DispatchStatus.FILED;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public String getOfpNumber() {
        return ofpNumber;
    }

    public void setOfpNumber(String ofpNumber) {
        this.ofpNumber = ofpNumber;
    }

    public String getPlannedFlightLevel() {
        return plannedFlightLevel;
    }

    public void setPlannedFlightLevel(String plannedFlightLevel) {
        this.plannedFlightLevel = plannedFlightLevel;
    }

    public int getCostIndex() {
        return costIndex;
    }

    public void setCostIndex(int costIndex) {
        this.costIndex = costIndex;
    }

    public BigDecimal getTripFuelKg() {
        return tripFuelKg;
    }

    public void setTripFuelKg(BigDecimal tripFuelKg) {
        this.tripFuelKg = tripFuelKg;
    }

    public BigDecimal getContingencyFuelKg() {
        return contingencyFuelKg;
    }

    public void setContingencyFuelKg(BigDecimal contingencyFuelKg) {
        this.contingencyFuelKg = contingencyFuelKg;
    }

    public BigDecimal getAlternateFuelKg() {
        return alternateFuelKg;
    }

    public void setAlternateFuelKg(BigDecimal alternateFuelKg) {
        this.alternateFuelKg = alternateFuelKg;
    }

    public BigDecimal getFinalReserveFuelKg() {
        return finalReserveFuelKg;
    }

    public void setFinalReserveFuelKg(BigDecimal finalReserveFuelKg) {
        this.finalReserveFuelKg = finalReserveFuelKg;
    }

    public BigDecimal getExtraHoldingFuelKg() {
        return extraHoldingFuelKg;
    }

    public void setExtraHoldingFuelKg(BigDecimal extraHoldingFuelKg) {
        this.extraHoldingFuelKg = extraHoldingFuelKg;
    }

    public BigDecimal getBlockFuelKg() {
        return blockFuelKg;
    }

    public void setBlockFuelKg(BigDecimal blockFuelKg) {
        this.blockFuelKg = blockFuelKg;
    }

    public String getAlternateAirportIata() {
        return alternateAirportIata;
    }

    public void setAlternateAirportIata(String alternateAirportIata) {
        this.alternateAirportIata = alternateAirportIata;
    }

    public int getEtopsRuleMinutes() {
        return etopsRuleMinutes;
    }

    public void setEtopsRuleMinutes(int etopsRuleMinutes) {
        this.etopsRuleMinutes = etopsRuleMinutes;
    }

    public String getDispatcherName() {
        return dispatcherName;
    }

    public void setDispatcherName(String dispatcherName) {
        this.dispatcherName = dispatcherName;
    }

    public DispatchStatus getDispatchStatus() {
        return dispatchStatus;
    }

    public void setDispatchStatus(DispatchStatus dispatchStatus) {
        this.dispatchStatus = dispatchStatus;
    }

    public String getCaptainSignature() {
        return captainSignature;
    }

    public void setCaptainSignature(String captainSignature) {
        this.captainSignature = captainSignature;
    }

    public List<FlightWaypoint> getWaypoints() {
        return waypoints;
    }

    public void setWaypoints(List<FlightWaypoint> waypoints) {
        this.waypoints = waypoints;
    }
}
