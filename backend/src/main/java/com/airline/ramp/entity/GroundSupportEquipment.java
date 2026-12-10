package com.airline.ramp.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import com.airline.ramp.enums.GseEquipmentType;
import com.airline.ramp.enums.GseTelematicsStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "ground_support_equipment")
public class GroundSupportEquipment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "gse_code", nullable = false, unique = true, length = 30)
    private String gseCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "equipment_type", nullable = false, length = 30)
    private GseEquipmentType equipmentType;

    @Column(name = "fuel_battery_percent", nullable = false)
    private int fuelBatteryPercent = 100;

    @Enumerated(EnumType.STRING)
    @Column(name = "telematics_status", nullable = false, length = 20)
    private GseTelematicsStatus telematicsStatus = GseTelematicsStatus.AVAILABLE;

    @Column(name = "assigned_gate", length = 20)
    private String assignedGate;

    public GroundSupportEquipment() {
    }

    public GroundSupportEquipment(Airport airport, String gseCode, GseEquipmentType equipmentType,
                                  int fuelBatteryPercent, GseTelematicsStatus telematicsStatus,
                                  String assignedGate) {
        this.airport = airport;
        this.gseCode = gseCode;
        this.equipmentType = equipmentType;
        this.fuelBatteryPercent = fuelBatteryPercent;
        this.telematicsStatus = telematicsStatus != null ? telematicsStatus : GseTelematicsStatus.AVAILABLE;
        this.assignedGate = assignedGate;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
    }

    public String getGseCode() {
        return gseCode;
    }

    public void setGseCode(String gseCode) {
        this.gseCode = gseCode;
    }

    public GseEquipmentType getEquipmentType() {
        return equipmentType;
    }

    public void setEquipmentType(GseEquipmentType equipmentType) {
        this.equipmentType = equipmentType;
    }

    public int getFuelBatteryPercent() {
        return fuelBatteryPercent;
    }

    public void setFuelBatteryPercent(int fuelBatteryPercent) {
        this.fuelBatteryPercent = fuelBatteryPercent;
    }

    public GseTelematicsStatus getTelematicsStatus() {
        return telematicsStatus;
    }

    public void setTelematicsStatus(GseTelematicsStatus telematicsStatus) {
        this.telematicsStatus = telematicsStatus;
    }

    public String getAssignedGate() {
        return assignedGate;
    }

    public void setAssignedGate(String assignedGate) {
        this.assignedGate = assignedGate;
    }
}
