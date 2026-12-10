export type NavigationProcedureType = 'SID' | 'STAR' | 'RNAV_TRANSITION' | 'MISSED_APPROACH';

export interface NavigationProcedureWaypoint {
  id: number;
  sequenceNumber: number;
  fixIdentifier: string;
  latitude: number;
  longitude: number;
  altitudeConstraintFeet?: number;
  speedLimitKnots?: number;
  isFlyoverFix: boolean;
}

export interface NavigationProcedure {
  id: number;
  airportId: number;
  airportIata: string;
  procedureName: string;
  procedureType: NavigationProcedureType;
  procedureTypeDescription: string;
  runwayIdentifier: string;
  transitionAltitudeFeet: number;
  initialAssignedAltitude: number;
  waypoints: NavigationProcedureWaypoint[];
}

export interface CreateNavigationProcedureRequest {
  airportId: number;
  procedureName: string;
  procedureType: NavigationProcedureType;
  runwayIdentifier: string;
  transitionAltitudeFeet?: number;
  initialAssignedAltitude?: number;
}
