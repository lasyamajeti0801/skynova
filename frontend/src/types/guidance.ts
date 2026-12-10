export type AerodromeNodeType =
  | 'GATE_STAND'
  | 'TAXIWAY_INTERSECTION'
  | 'RUNWAY_HOLDING_POINT'
  | 'DEICING_PAD'
  | 'RUNWAY_ENTRY';

export type TaxiClearanceStatus = 'ISSUED' | 'ACTIVE' | 'HOLD_SHORT' | 'COMPLETED' | 'CANCELLED';

export interface AerodromeSurfaceNode {
  id: number;
  airportId: number;
  airportIata: string;
  nodeIdentifier: string;
  nodeType: AerodromeNodeType;
  nodeTypeDescription: string;
  latitude: number;
  longitude: number;
  isCat3StopbarEquipped: boolean;
  isStopbarIlluminated: boolean;
}

export interface AerodromeTaxiClearance {
  id: number;
  clearanceCode: string;
  flightId: number;
  flightNumber: string;
  originNode: string;
  destinationNode: string;
  routingPath: string;
  assignedTransponderModeS: string;
  assignedPushbackHeading?: number;
  clearanceStatus: TaxiClearanceStatus;
  controllerCallsign: string;
}

export interface IssueTaxiClearanceRequest {
  flightId: number;
  originNode: string;
  destinationNode: string;
  routingPath: string;
  assignedTransponderModeS: string;
  assignedPushbackHeading?: number;
  controllerCallsign?: string;
}
