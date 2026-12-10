export type MaintenanceLogType =
  | 'TRANSIT_CHECK'
  | 'A_CHECK'
  | 'C_CHECK'
  | 'PILOT_SNAG_REPORT'
  | 'UNSCHEDULED_REPAIR';

export type MelCategory =
  | 'NONE'
  | 'CAT_A_URGENT'
  | 'CAT_B_3_DAYS'
  | 'CAT_C_10_DAYS'
  | 'CAT_D_120_DAYS';

export type MaintenanceStatus = 'OPEN' | 'IN_PROGRESS' | 'DEFERRED' | 'CLOSED';

export interface MaintenanceLog {
  id: number;
  aircraftId: number;
  aircraftRegistration: string;
  aircraftModel: string;
  logNumber: string;
  logType: MaintenanceLogType;
  title: string;
  description: string;
  melCategory: MelCategory;
  grounding: boolean;
  status: MaintenanceStatus;
  reportedByPilot?: string;
  certifiedByEngineer?: string;
  actionTaken?: string;
  reportedAt: string;
  closedAt?: string;
}

export interface CreateMaintenanceLogRequest {
  aircraftId: number;
  logType: MaintenanceLogType;
  title: string;
  description: string;
  melCategory: MelCategory;
  grounding: boolean;
  reportedByPilot?: string;
}

export interface CloseMaintenanceLogRequest {
  status: MaintenanceStatus;
  certifiedByEngineer: string;
  actionTaken: string;
}

export interface AirworthinessCheckResult {
  aircraftId: number;
  registrationNumber: string;
  modelName: string;
  airworthy: boolean;
  activeGroundingLogCount: number;
  openLogCount: number;
  activeGroundingLogs: MaintenanceLog[];
}
