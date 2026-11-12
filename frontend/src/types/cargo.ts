export type AwbStatus =
  | 'BOOKED'
  | 'RECEIVED_AT_TERMINAL'
  | 'CUSTOMS_CLEARED'
  | 'LOADED'
  | 'IN_TRANSIT'
  | 'DELIVERED'
  | 'ON_HOLD';

export type UldType = 'AKE_LD3' | 'AKH_LD3_45' | 'PMC_PALLET' | 'PAG_PALLET';

export type UldServiceability = 'SERVICEABLE' | 'DAMAGED' | 'UNDER_REPAIR' | 'RETIRED';

export type SpecialHandlingCode = 'GEN' | 'PER' | 'DGR' | 'VAL' | 'PIL' | 'AVI' | 'HUM';

export interface AirWaybill {
  id: number;
  awbNumber: string;
  flightId?: number;
  flightNumber?: string;
  originAirportId: number;
  originIata: string;
  destinationAirportId: number;
  destinationIata: string;
  shipperName: string;
  consigneeName: string;
  piecesCount: number;
  grossWeightKg: number;
  chargeableWeightKg: number;
  declaredValueCustoms?: number;
  natureOfGoods: string;
  specialHandlingCode: SpecialHandlingCode;
  specialHandlingDescription: string;
  awbStatus: AwbStatus;
  createdAt: string;
}

export interface UnitLoadDevice {
  id: number;
  uldCode: string;
  uldType: UldType;
  uldTypeDescription: string;
  ownerAirlineId: number;
  ownerAirlineCode: string;
  tareWeightKg: number;
  maxGrossWeightKg: number;
  currentAirportId: number;
  currentAirportIata: string;
  currentLocationRef?: string;
  serviceabilityStatus: UldServiceability;
}

export interface CargoUldManifestItem {
  id: number;
  uldId: number;
  uldCode: string;
  awbId: number;
  awbNumber: string;
  shipperName: string;
  consigneeName: string;
  loadedPieces: number;
  loadedWeightKg: number;
  compartmentPosition: string;
}

export interface CreateAirWaybillRequest {
  flightId?: number;
  originAirportId: number;
  destinationAirportId: number;
  shipperName: string;
  consigneeName: string;
  piecesCount: number;
  grossWeightKg: number;
  chargeableWeightKg: number;
  declaredValueCustoms?: number;
  natureOfGoods: string;
  specialHandlingCode?: SpecialHandlingCode;
}

export interface AssignCargoToUldRequest {
  uldId: number;
  awbId: number;
  loadedPieces: number;
  loadedWeightKg: number;
  compartmentPosition?: string;
}
