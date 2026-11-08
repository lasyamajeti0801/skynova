export interface Airport {
  id: number;
  name: string;
  iataCode: string;
  icaoCode: string;
  city: string;
  country: string;
  timezone: string;
  latitude?: number;
  longitude?: number;
  status: string;
  terminalCount: number;
  runwayCount: number;
  createdAt: string;
}

export interface Terminal {
  id: number;
  airportId: number;
  airportIata: string;
  name: string;
  description?: string;
  gateCount: number;
  counterCount: number;
}

export type GateStatus = 'AVAILABLE' | 'OCCUPIED' | 'MAINTENANCE' | 'CLOSED';

export interface Gate {
  id: number;
  terminalId: number;
  terminalName: string;
  airportId: number;
  airportIata: string;
  gateNumber: string;
  status: GateStatus;
}

export type RunwayStatus = 'OPERATIONAL' | 'MAINTENANCE' | 'CLOSED';

export interface Runway {
  id: number;
  airportId: number;
  airportIata: string;
  runwayIdentifier: string;
  lengthMeters: number;
  surfaceType: string;
  status: RunwayStatus;
}
