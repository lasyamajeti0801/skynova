package com.airline.atc.entity;

import com.airline.airport.entity.Airport;
import com.airline.atc.enums.TaxiwayNodeType;
import com.airline.common.entity.BaseEntity;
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
        name = "airport_taxiway_nodes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"airport_id", "node_identifier"})
)
public class AirportTaxiwayNode extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "node_identifier", nullable = false, length = 20)
    private String nodeIdentifier;

    @Enumerated(EnumType.STRING)
    @Column(name = "node_type", nullable = false, length = 30)
    private TaxiwayNodeType nodeType;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 6)
    private BigDecimal longitude;

    @Column(name = "connected_node_ids", columnDefinition = "TEXT")
    private String connectedNodeIds;

    @Column(name = "max_wingspan_meters", precision = 5, scale = 2)
    private BigDecimal maxWingspanMeters = new BigDecimal("80.0");

    public AirportTaxiwayNode() {
    }

    public AirportTaxiwayNode(Airport airport, String nodeIdentifier, TaxiwayNodeType nodeType,
                              BigDecimal latitude, BigDecimal longitude, String connectedNodeIds,
                              BigDecimal maxWingspanMeters) {
        this.airport = airport;
        this.nodeIdentifier = nodeIdentifier;
        this.nodeType = nodeType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.connectedNodeIds = connectedNodeIds;
        this.maxWingspanMeters = maxWingspanMeters != null ? maxWingspanMeters : new BigDecimal("80.0");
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

    public TaxiwayNodeType getNodeType() {
        return nodeType;
    }

    public void setNodeType(TaxiwayNodeType nodeType) {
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

    public String getConnectedNodeIds() {
        return connectedNodeIds;
    }

    public void setConnectedNodeIds(String connectedNodeIds) {
        this.connectedNodeIds = connectedNodeIds;
    }

    public BigDecimal getMaxWingspanMeters() {
        return maxWingspanMeters;
    }

    public void setMaxWingspanMeters(BigDecimal maxWingspanMeters) {
        this.maxWingspanMeters = maxWingspanMeters;
    }
}
