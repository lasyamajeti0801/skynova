package com.airline.ramp.dto;

import com.airline.ramp.enums.GseEquipmentType;
import com.airline.ramp.enums.GseTelematicsStatus;

public class GroundSupportEquipmentDto {

    private Long id;
    private Long airportId;
    private String airportIata;
    private String gseCode;
    private GseEquipmentType equipmentType;
    private String equipmentTypeDescription;
    private int fuelBatteryPercent;
    private GseTelematicsStatus telematicsStatus;
    private String assignedGate;

    public GroundSupportEquipmentDto() {
    }

    public GroundSupportEquipmentDto(Long id, Long airportId, String airportIata,
                                     String gseCode, GseEquipmentType equipmentType,
                                     String equipmentTypeDescription, int fuelBatteryPercent,
                                     GseTelematicsStatus telematicsStatus, String assignedGate) {
        this.id = id;
        this.airportId = airportId;
        this.airportIata = airportIata;
        this.gseCode = gseCode;
        this.equipmentType = equipmentType;
        this.equipmentTypeDescription = equipmentTypeDescription;
        this.fuelBatteryPercent = fuelBatteryPercent;
        this.telematicsStatus = telematicsStatus;
        this.assignedGate = assignedGate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAirportId() {
        return airportId;
    }

    public void setAirportId(Long airportId) {
        this.airportId = airportId;
    }

    public String getAirportIata() {
        return airportIata;
    }

    public void setAirportIata(String airportIata) {
        this.airportIata = airportIata;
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

    public String getEquipmentTypeDescription() {
        return equipmentTypeDescription;
    }

    public void setEquipmentTypeDescription(String equipmentTypeDescription) {
        this.equipmentTypeDescription = equipmentTypeDescription;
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
