export interface Airline {
  id: number;
  name: string;
  iataCode: string;
  icaoCode: string;
  callsign?: string;
  country: string;
  logoUrl?: string;
  status: 'ACTIVE' | 'SUSPENDED' | 'INACTIVE';
  fleetSize: number;
  branchCount: number;
  createdAt: string;
}

export interface AirlineBranch {
  id: number;
  airlineId: number;
  airlineName: string;
  airportId: number;
  airportIata: string;
  airportName: string;
  contactPhone?: string;
  contactEmail?: string;
  stationManager?: string;
}
