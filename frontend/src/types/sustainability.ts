export type CorsiaComplianceStatus = 'COMPLIANT' | 'OFFSET_REQUIRED' | 'NON_COMPLIANT';

export type OffsetProjectType =
  | 'REFORESTATION'
  | 'DIRECT_AIR_CAPTURE'
  | 'OCEAN_KELP_RESTORATION'
  | 'METHANE_CAPTURE';

export interface SafFuelDepot {
  id: number;
  airportId: number;
  airportIata: string;
  depotName: string;
  safBlendRatioPercent: number;
  currentVolumeLiters: number;
  capacityLiters: number;
  pricePremiumPerLiter: number;
  fillPercentage: number;
}

export interface FlightEmissionsCorsiaRecord {
  id: number;
  flightId: number;
  flightNumber: string;
  originIata: string;
  destinationIata: string;
  fuelBurnedKg: number;
  safFuelUsedKg: number;
  safPercentage: number;
  grossCo2MetricTons: number;
  netCo2MetricTons: number;
  co2SavedMetricTons: number;
  corsiaComplianceStatus: CorsiaComplianceStatus;
  verifiedAt: string;
}

export interface CarbonOffsetProject {
  id: number;
  projectName: string;
  projectType: OffsetProjectType;
  projectTypeDescription: string;
  certificationStandard: string;
  costPerMetricTon: number;
  isActive: boolean;
}

export interface RecordFlightEmissionsRequest {
  flightId: number;
  fuelBurnedKg: number;
  safFuelUsedKg?: number;
}
