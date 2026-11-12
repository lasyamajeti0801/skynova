export type TurnaroundMilestoneStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'DELAYED';

export type GseEquipmentType =
  | 'PUSHBACK_TUG'
  | 'BELT_LOADER'
  | 'GPU_POWER_UNIT'
  | 'ASU_AIR_START'
  | 'CATERING_TRUCK'
  | 'DEICING_RIG';

export type GseTelematicsStatus = 'AVAILABLE' | 'ASSIGNED_TO_GATE' | 'IN_MAINTENANCE' | 'OFFLINE';

export type DeicingFluidType = 'TYPE_I_DEICE' | 'TYPE_IV_ANTI_ICE';

export interface AircraftTurnaroundSchedule {
  id: number;
  flightId: number;
  flightNumber: string;
  originIata: string;
  destinationIata: string;
  turnaroundTargetMinutes: number;
  chocksOnTime?: string;
  chocksOffTime?: string;
  debarkationStatus: TurnaroundMilestoneStatus;
  refuelingStatus: TurnaroundMilestoneStatus;
  cateringStatus: TurnaroundMilestoneStatus;
  cleaningStatus: TurnaroundMilestoneStatus;
  baggageCargoStatus: TurnaroundMilestoneStatus;
  boardingStatus: TurnaroundMilestoneStatus;
  criticalPathDelayReason?: string;
  completionPercentage: number;
}

export interface UpdateTurnaroundMilestoneRequest {
  flightId: number;
  debarkationStatus?: TurnaroundMilestoneStatus;
  refuelingStatus?: TurnaroundMilestoneStatus;
  cateringStatus?: TurnaroundMilestoneStatus;
  cleaningStatus?: TurnaroundMilestoneStatus;
  baggageCargoStatus?: TurnaroundMilestoneStatus;
  boardingStatus?: TurnaroundMilestoneStatus;
  criticalPathDelayReason?: string;
}

export interface GroundSupportEquipment {
  id: number;
  airportId: number;
  airportIata: string;
  gseCode: string;
  equipmentType: GseEquipmentType;
  equipmentTypeDescription: string;
  fuelBatteryPercent: number;
  telematicsStatus: GseTelematicsStatus;
  assignedGate?: string;
}

export interface AircraftDeicingLog {
  id: number;
  flightId: number;
  flightNumber: string;
  deiceBay: string;
  fluidType: DeicingFluidType;
  fluidTypeDescription: string;
  fluidMixRatio: string;
  applicationStartTime: string;
  applicationEndTime: string;
  holdoverTimeMinutes: number;
  holdoverExpiresAt: string;
  isHoldoverActive: boolean;
  technicianSignature: string;
}

export interface RecordDeicingRequest {
  flightId: number;
  deiceBay: string;
  fluidType: DeicingFluidType;
  fluidMixRatio?: string;
  holdoverTimeMinutes?: number;
  technicianSignature: string;
}
