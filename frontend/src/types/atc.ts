export type TaxiwayNodeType =
  | 'RUNWAY_ENTRY'
  | 'RUNWAY_EXIT'
  | 'HOLDING_POINT'
  | 'APRON_INTERSECTION'
  | 'DEICING_PAD'
  | 'GATE_STAND';

export type ClearanceType =
  | 'PUSHBACK_STARTUP'
  | 'TAXI_OUTBOUND'
  | 'HOLD_SHORT'
  | 'LINE_UP_WAIT'
  | 'TAKEOFF_ROLL'
  | 'LANDING_ROLLOUT'
  | 'TAXI_INBOUND';

export type ClearanceStatus = 'ISSUED' | 'ACKNOWLEDGED' | 'EXECUTED' | 'CANCELLED';

export type SlotMovementType = 'ARRIVAL' | 'DEPARTURE';

export interface AirportTaxiwayNode {
  id: number;
  airportId: number;
  airportIata: string;
  nodeIdentifier: string;
  nodeType: TaxiwayNodeType;
  latitude: number;
  longitude: number;
  connectedNodeIds?: string;
  maxWingspanMeters: number;
}

export interface ApronMovementClearance {
  id: number;
  flightId: number;
  flightNumber: string;
  clearanceType: ClearanceType;
  clearanceTypeDescription: string;
  assignedRoute: string;
  issuedByController: string;
  assignedFrequency: string;
  transponderSquawk: string;
  status: ClearanceStatus;
  issuedAt: string;
}

export interface AcdmMilestone {
  id: number;
  flightId: number;
  flightNumber: string;
  sobt: string;
  eobt?: string;
  tobt?: string;
  tsat?: string;
  ttot?: string;
  asat?: string;
  aobt?: string;
  atot?: string;
  taxiOutDurationMinutes: number;
  deicingRequired: boolean;
}

export interface AirportSlotAllocation {
  id: number;
  airportId: number;
  airportIata: string;
  airlineId: number;
  airlineCode: string;
  airlineName: string;
  slotTime: string;
  movementType: SlotMovementType;
  season: string;
  historicalPrecedence: boolean;
  status: string;
}

export interface GroundMovementRadar {
  airportId: number;
  airportIata: string;
  airportName: string;
  surfaceNodes: AirportTaxiwayNode[];
  activeClearances: ApronMovementClearance[];
  aircraftOnGroundCount: number;
  taxiingOutCount: number;
  taxiingInCount: number;
  holdingShortCount: number;
}

export interface IssueClearanceRequest {
  flightId: number;
  clearanceType: ClearanceType;
  assignedRoute: string;
  assignedFrequency?: string;
  transponderSquawk?: string;
}

export interface UpdateAcdmRequest {
  tobt?: string;
  tsat?: string;
  ttot?: string;
  asat?: string;
  aobt?: string;
  atot?: string;
  taxiOutDurationMinutes?: number;
  deicingRequired?: boolean;
}
