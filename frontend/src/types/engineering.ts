export type MelRectificationCategory = 'CAT_A' | 'CAT_B' | 'CAT_C' | 'CAT_D';

export type PartServiceabilityStatus = 'SERVICEABLE' | 'UNSERVICEABLE' | 'IN_OVERHAUL';

export interface AircraftTechLogEntry {
  id: number;
  aircraftId: number;
  tailNumber: string;
  logNumber: string;
  flightId?: number;
  flightNumber?: string;
  defectDescription: string;
  melItemReference?: string;
  melRectificationCategory?: MelRectificationCategory;
  melCategoryDescription?: string;
  correctiveActionTaken?: string;
  licensedEngineerLicenseNumber?: string;
  isDeferralOpen: boolean;
  createdAt: string;
}

export interface AircraftRotablePart {
  id: number;
  partNumber: string;
  serialNumber: string;
  partName: string;
  currentInstalledAircraftId?: number;
  tailNumber?: string;
  flightHoursAccumulated: number;
  flightCyclesAccumulated: number;
  timeBeforeOverhaulHours: number;
  serviceabilityStatus: PartServiceabilityStatus;
  serviceabilityStatusDescription: string;
}

export interface CreateTechLogEntryRequest {
  aircraftId: number;
  flightId?: number;
  defectDescription: string;
  melItemReference?: string;
  melRectificationCategory?: MelRectificationCategory;
  correctiveActionTaken?: string;
  licensedEngineerLicenseNumber?: string;
  isDeferralOpen?: boolean;
}
