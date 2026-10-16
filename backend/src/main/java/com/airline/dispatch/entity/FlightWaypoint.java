package com.airline.dispatch.entity;

import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "flight_waypoints")
public class FlightWaypoint extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ofp_id", nullable = false)
    private OperationalFlightPlan operationalFlightPlan;

    @Column(name = "sequence_order", nullable = false)
    private int sequenceOrder;

    @Column(name = "waypoint_ident", nullable = false, length = 10)
    private String waypointIdent;

    @Column(name = "airway", length = 10)
    private String airway = "DIRECT";

    @Column(name = "latitude", nullable = false, precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 6)
    private BigDecimal longitude;

    @Column(name = "flight_level", nullable = false, length = 10)
    private String flightLevel;

    @Column(name = "wind_component_kts")
    private int windComponentKts = 0;

    @Column(name = "temperature_celsius")
    private int temperatureCelsius = -48;

    public FlightWaypoint() {
    }

    public FlightWaypoint(OperationalFlightPlan operationalFlightPlan, int sequenceOrder,
                          String waypointIdent, String airway, BigDecimal latitude,
                          BigDecimal longitude, String flightLevel, int windComponentKts,
                          int temperatureCelsius) {
        this.operationalFlightPlan = operationalFlightPlan;
        this.sequenceOrder = sequenceOrder;
        this.waypointIdent = waypointIdent;
        this.airway = airway != null ? airway : "DIRECT";
        this.latitude = latitude;
        this.longitude = longitude;
        this.flightLevel = flightLevel;
        this.windComponentKts = windComponentKts;
        this.temperatureCelsius = temperatureCelsius;
    }

    public OperationalFlightPlan getOperationalFlightPlan() {
        return operationalFlightPlan;
    }

    public void setOperationalFlightPlan(OperationalFlightPlan operationalFlightPlan) {
        this.operationalFlightPlan = operationalFlightPlan;
    }

    public int getSequenceOrder() {
        return sequenceOrder;
    }

    public void setSequenceOrder(int sequenceOrder) {
        this.sequenceOrder = sequenceOrder;
    }

    public String getWaypointIdent() {
        return waypointIdent;
    }

    public void setWaypointIdent(String waypointIdent) {
        this.waypointIdent = waypointIdent;
    }

    public String getAirway() {
        return airway;
    }

    public void setAirway(String airway) {
        this.airway = airway;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getFlightLevel() {
        return flightLevel;
    }

    public void setFlightLevel(String flightLevel) {
        this.flightLevel = flightLevel;
    }

    public int getWindComponentKts() {
        return windComponentKts;
    }

    public void setWindComponentKts(int windComponentKts) {
        this.windComponentKts = windComponentKts;
    }

    public int getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(int temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }
}
