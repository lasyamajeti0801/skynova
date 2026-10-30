package com.airline.navigation.entity;

import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "navigation_procedure_waypoints")
public class NavigationProcedureWaypoint extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "procedure_id", nullable = false)
    private NavigationProcedure procedure;

    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber;

    @Column(name = "fix_identifier", nullable = false, length = 10)
    private String fixIdentifier;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "altitude_constraint_feet")
    private Integer altitudeConstraintFeet;

    @Column(name = "speed_limit_knots")
    private Integer speedLimitKnots;

    @Column(name = "is_flyover_fix", nullable = false)
    private boolean isFlyoverFix = false;

    public NavigationProcedureWaypoint() {
    }

    public NavigationProcedureWaypoint(NavigationProcedure procedure, int sequenceNumber,
                                       String fixIdentifier, BigDecimal latitude,
                                       BigDecimal longitude, Integer altitudeConstraintFeet,
                                       Integer speedLimitKnots, boolean isFlyoverFix) {
        this.procedure = procedure;
        this.sequenceNumber = sequenceNumber;
        this.fixIdentifier = fixIdentifier;
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitudeConstraintFeet = altitudeConstraintFeet;
        this.speedLimitKnots = speedLimitKnots;
        this.isFlyoverFix = isFlyoverFix;
    }

    public NavigationProcedure getProcedure() {
        return procedure;
    }

    public void setProcedure(NavigationProcedure procedure) {
        this.procedure = procedure;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getFixIdentifier() {
        return fixIdentifier;
    }

    public void setFixIdentifier(String fixIdentifier) {
        this.fixIdentifier = fixIdentifier;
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

    public Integer getAltitudeConstraintFeet() {
        return altitudeConstraintFeet;
    }

    public void setAltitudeConstraintFeet(Integer altitudeConstraintFeet) {
        this.altitudeConstraintFeet = altitudeConstraintFeet;
    }

    public Integer getSpeedLimitKnots() {
        return speedLimitKnots;
    }

    public void setSpeedLimitKnots(Integer speedLimitKnots) {
        this.speedLimitKnots = speedLimitKnots;
    }

    public boolean isFlyoverFix() {
        return isFlyoverFix;
    }

    public void setFlyoverFix(boolean flyoverFix) {
        isFlyoverFix = flyoverFix;
    }
}
