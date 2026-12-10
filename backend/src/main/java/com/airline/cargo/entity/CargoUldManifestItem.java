package com.airline.cargo.entity;

import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "cargo_uld_manifest_items")
public class CargoUldManifestItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uld_id", nullable = false)
    private UnitLoadDevice uld;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "awb_id", nullable = false)
    private AirWaybill awb;

    @Column(name = "loaded_pieces", nullable = false)
    private int loadedPieces;

    @Column(name = "loaded_weight_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal loadedWeightKg;

    @Column(name = "compartment_position", length = 20)
    private String compartmentPosition;

    public CargoUldManifestItem() {
    }

    public CargoUldManifestItem(UnitLoadDevice uld, AirWaybill awb, int loadedPieces,
                                BigDecimal loadedWeightKg, String compartmentPosition) {
        this.uld = uld;
        this.awb = awb;
        this.loadedPieces = loadedPieces;
        this.loadedWeightKg = loadedWeightKg;
        this.compartmentPosition = compartmentPosition;
    }

    public UnitLoadDevice getUld() {
        return uld;
    }

    public void setUld(UnitLoadDevice uld) {
        this.uld = uld;
    }

    public AirWaybill getAwb() {
        return awb;
    }

    public void setAwb(AirWaybill awb) {
        this.awb = awb;
    }

    public int getLoadedPieces() {
        return loadedPieces;
    }

    public void setLoadedPieces(int loadedPieces) {
        this.loadedPieces = loadedPieces;
    }

    public BigDecimal getLoadedWeightKg() {
        return loadedWeightKg;
    }

    public void setLoadedWeightKg(BigDecimal loadedWeightKg) {
        this.loadedWeightKg = loadedWeightKg;
    }

    public String getCompartmentPosition() {
        return compartmentPosition;
    }

    public void setCompartmentPosition(String compartmentPosition) {
        this.compartmentPosition = compartmentPosition;
    }
}
