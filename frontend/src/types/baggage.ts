export type BaggageStatus =
  | 'CHECKED_IN'
  | 'SECURITY_SCREENED'
  | 'SORTED'
  | 'LOADED'
  | 'IN_TRANSIT'
  | 'UNLOADED'
  | 'CAROUSEL_DELIVERED'
  | 'LOST'
  | 'DAMAGED';

export type CargoCompartment = 'FORWARD_HOLD' | 'AFT_HOLD' | 'BULK_HOLD';

export type PirClaimStatus = 'FILED' | 'LOCATED' | 'DISPATCHED' | 'RESOLVED' | 'COMPENSATED';

export interface BaggageItem {
  id: number;
  tagNumber: string;
  passengerId: number;
  passengerName: string;
  pnr: string;
  flightId: number;
  flightNumber: string;
  weightKg: number;
  status: BaggageStatus;
  cargoCompartment: CargoCompartment;
  rfidEpc?: string;
  destinationCarousel: string;
  lastScannedAt: string;
  lastScannedLocation: string;
}

export interface ScanEvent {
  id: number;
  status: BaggageStatus;
  scannedLocation: string;
  scannedBy?: string;
  scannedAt: string;
  comments?: string;
}

export interface BaggageTracking {
  baggage: BaggageItem;
  currentStageIndex: number;
  scanHistory: ScanEvent[];
}

export interface CargoHoldWeightBalance {
  flightId: number;
  flightNumber: string;
  aircraftModel: string;
  aircraftRegistration: string;
  forwardHoldWeightKg: number;
  aftHoldWeightKg: number;
  bulkHoldWeightKg: number;
  totalBaggageWeightKg: number;
  estimatedPassengerWeightKg: number;
  totalPayloadWeightKg: number;
  maxCargoCapacityKg: number;
  maxTakeoffWeightKg: number;
  centerOfGravityMacPercent: number;
  balanceStatus: 'OPTIMAL' | 'FORWARD_HEAVY' | 'AFT_HEAVY' | 'OVERWEIGHT';
  flightCleared: boolean;
}

export interface LostLuggageClaim {
  id: number;
  pirReference: string;
  tagNumber: string;
  pnr: string;
  passengerName: string;
  flightNumber: string;
  claimStatus: PirClaimStatus;
  bagDescription: string;
  deliveryAddress?: string;
  contactPhone?: string;
  compensationAmount: number;
  filedAt: string;
  resolvedAt?: string;
}

export interface FilePirClaimRequest {
  pnr: string;
  passengerId: number;
  flightId: number;
  tagNumber?: string;
  bagDescription: string;
  deliveryAddress?: string;
  contactPhone?: string;
}
