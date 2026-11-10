export type CrewRole =
  | 'CAPTAIN'
  | 'FIRST_OFFICER'
  | 'FLIGHT_PURSER'
  | 'FLIGHT_ATTENDANT'
  | 'MAINTENANCE_ENGINEER';

export type RosterStatus = 'SCHEDULED' | 'CHECKED_IN' | 'COMPLETED' | 'CANCELLED';

export interface CrewMember {
  id: number;
  employeeId: string;
  firstName: string;
  lastName: string;
  fullName: string;
  email: string;
  phone?: string;
  role: CrewRole;
  aircraftTypeRating: string;
  licenseNumber: string;
  licenseExpiry: string;
  medicalExpiry: string;
  totalFlightHours: number;
  lastDutyEnd?: string;
  active: boolean;
}

export interface CreateCrewMemberRequest {
  employeeId: string;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  role: CrewRole;
  aircraftTypeRating: string;
  licenseNumber: string;
  licenseExpiry: string;
  medicalExpiry: string;
  totalFlightHours?: number;
}

export interface RosterAssignment {
  id: number;
  crewMemberId: number;
  employeeId: string;
  crewName: string;
  roleOnFlight: CrewRole;
  flightId: number;
  flightNumber: string;
  reportTime: string;
  releaseTime: string;
  dutyDurationMinutes: number;
  status: RosterStatus;
}

export interface AssignCrewRequest {
  crewMemberId: number;
  flightId: number;
  roleOnFlight: CrewRole;
}

export interface FtlComplianceResult {
  crewMemberId: number;
  employeeId: string;
  crewName: string;
  compliant: boolean;
  restHoursSinceLastDuty: number;
  minimumRestHoursRequired: number;
  projectedDutyMinutes: number;
  maxFlightDutyPeriodMinutes: number;
  licenseValid: boolean;
  medicalValid: boolean;
  typeRatingValid: boolean;
  violations: string[];
}
