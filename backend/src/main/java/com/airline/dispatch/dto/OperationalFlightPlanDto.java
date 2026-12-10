package com.airline.dispatch.dto;

import com.airline.dispatch.enums.DispatchStatus;

import java.math.BigDecimal;
import java.util.List;

public class OperationalFlightPlanDto {

    private Long id;
    private Long flightId;
    private String flightNumber;
    private String originIata;
    private String destinationIata;
    private String ofpNumber;
    private String plannedFlightLevel;
    private int costIndex;
    private BigDecimal tripFuelKg;
    private BigDecimal contingencyFuelKg;
    private BigDecimal alternateFuelKg;
    private BigDecimal finalReserveFuelKg;
    private BigDecimal extraHoldingFuelKg;
    private BigDecimal blockFuelKg;
    private String alternateAirportIata;
    private int etopsRuleMinutes;
    private String dispatcherName;
    private DispatchStatus dispatchStatus;
    private String captainSignature;
    private List<FlightWaypointDto> waypoints;

    public OperationalFlightPlanDto() {
    }

    public OperationalFlightPlanDto(Long id, Long flightId, String flightNumber,
                                    String originIata, String destinationIata,
                                    String ofpNumber, String plannedFlightLevel,
                                    int costIndex, BigDecimal tripFuelKg,
                                    BigDecimal contingencyFuelKg, BigDecimal alternateFuelKg,
                                    BigDecimal finalReserveFuelKg, BigDecimal extraHoldingFuelKg,
                                    BigDecimal blockFuelKg, String alternateAirportIata,
                                    int etopsRuleMinutes, String dispatcherName,
                                    DispatchStatus dispatchStatus, String captainSignature,
                                    List<FlightWaypointDto> waypoints) {
        this.id = id;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.originIata = originIata;
        this.destinationIata = destinationIata;
        this.ofpNumber = ofpNumber;
        this.plannedFlightLevel = plannedFlightLevel;
        this.costIndex = costIndex;
        this.tripFuelKg = tripFuelKg;
        this.contingencyFuelKg = contingencyFuelKg;
        this.alternateFuelKg = alternateFuelKg;
        this.finalReserveFuelKg = finalReserveFuelKg;
        this.extraHoldingFuelKg = extraHoldingFuelKg;
        this.blockFuelKg = blockFuelKg;
        this.alternateAirportIata = alternateAirportIata;
        this.etopsRuleMinutes = etopsRuleMinutes;
        this.dispatcherName = dispatcherName;
        this.dispatchStatus = dispatchStatus;
        this.captainSignature = captainSignature;
        this.waypoints = waypoints;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getOriginIata() {
        return originIata;
    }

    public void setOriginIata(String originIata) {
        this.originIata = originIata;
    }

    public String getDestinationIata() {
        return destinationIata;
    }

    public void setDestinationIata(String destinationIata) {
        this.destinationIata = destinationIata;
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

    public List<FlightWaypointDto> getWaypoints() {
        return waypoints;
    }

    public void setWaypoints(List<FlightWaypointDto> waypoints) {
        this.waypoints = waypoints;
    }
}
