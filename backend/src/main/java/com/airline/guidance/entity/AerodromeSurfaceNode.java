package com.airline.guidance.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import com.airline.guidance.enums.AerodromeNodeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(
        name = "aerodrome_surface_nodes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"airport_id", "node_identifier"})
)
public class AerodromeSurfaceNode extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "node_identifier", nullable = false, length = 40)
    private String nodeIdentifier;

    @Enumerated(EnumType.STRING)
    @Column(name = "node_type", nullable = false, length = 30)
    private AerodromeNodeType nodeType;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "is_cat3_stopbar_equipped", nullable = false)
    private boolean isCat3StopbarEquipped = false;

    @Column(name = "is_stopbar_illuminated", nullable = false)
    private boolean isStopbarIlluminated = false;

    public AerodromeSurfaceNode() {
    }

    public AerodromeSurfaceNode(Airport airport, String nodeIdentifier, AerodromeNodeType nodeType,
                                BigDecimal latitude, BigDecimal longitude,
                                boolean isCat3StopbarEquipped, boolean isStopbarIlluminated) {
        this.airport = airport;
        this.nodeIdentifier = nodeIdentifier;
        this.nodeType = nodeType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isCat3StopbarEquipped = isCat3StopbarEquipped;
        this.isStopbarIlluminated = isStopbarIlluminated;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
    }

    public String getNodeIdentifier() {
        return nodeIdentifier;
    }

    public void setNodeIdentifier(String nodeIdentifier) {
        this.nodeIdentifier = nodeIdentifier;
    }

    public AerodromeNodeType getNodeType() {
        return nodeType;
    }

    public void setNodeType(AerodromeNodeType nodeType) {
        this.nodeType = nodeType;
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

    public boolean isCat3StopbarEquipped() {
        return isCat3StopbarEquipped;
    }

    public void setCat3StopbarEquipped(boolean cat3StopbarEquipped) {
        isCat3StopbarEquipped = cat3StopbarEquipped;
    }

    public boolean isStopbarIlluminated() {
        return isStopbarIlluminated;
    }

    public void setStopbarIlluminated(boolean stopbarIlluminated) {
        isStopbarIlluminated = stopbarIlluminated;
    }
}
