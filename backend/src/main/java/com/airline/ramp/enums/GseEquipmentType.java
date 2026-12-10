package com.airline.ramp.enums;

public enum GseEquipmentType {
    PUSHBACK_TUG("Aircraft Pushback Tractor"),
    BELT_LOADER("Mobile Conveyor Belt Loader"),
    GPU_POWER_UNIT("Ground Power Unit 400Hz/28VDC"),
    ASU_AIR_START("Pneumatic Air Start Unit"),
    CATERING_TRUCK("High-Lift Gourmet Catering Truck"),
    DEICING_RIG("Enclosed Boom Aircraft Deicing Rig");

    private final String description;

    GseEquipmentType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
