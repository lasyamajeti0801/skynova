export type FlightStatus =
  | 'SCHEDULED'
  | 'BOARDING'
  | 'DEPARTED'
  | 'IN_AIR'
  | 'LANDED'
  | 'DELAYED'
  | 'CANCELLED'
  | 'COMPLETED';

export type DelayReason =
  | 'WEATHER'
  | 'TECHNICAL'
  | 'AIR_TRAFFIC_CONTROL'
  | 'SECURITY'
  | 'CREW'
  | 'LATE_INBOUND_AIRCRAFT'
  | 'GROUND_HANDLING'
  | 'OTHER';

export type RouteStatus = 'ACTIVE' | 'SUSPENDED';

export interface Route {
  id: number;
  airlineId: number;
  airlineName: string;
  airlineIata: string;
  originAirportId: number;
  originIata: string;
  originCity: string;
  destinationAirportId: number;
  destinationIata: string;
  destinationCity: string;
  distanceKm: number;
  estimatedDurationMinutes: number;
  status: RouteStatus;
}

export interface Flight {
  id: number;
  flightNumber: string;
  airlineId: number;
  airlineName: string;
  airlineIata: string;
  routeId: number;
  originIata: string;
  originCity: string;
  destinationIata: string;
  destinationCity: string;
  aircraftId: number;
  aircraftRegistration: string;
  aircraftModel: string;
  departureGateId?: number;
  departureGateNumber?: string;
  arrivalGateId?: number;
  arrivalGateNumber?: string;
  departureRunwayId?: number;
  departureRunwayIdentifier?: string;
  arrivalRunwayId?: number;
  arrivalRunwayIdentifier?: string;
  scheduledDepartureTime: string;
  scheduledArrivalTime: string;
  actualDepartureTime?: string;
  actualArrivalTime?: string;
  status: FlightStatus;
  delayMinutes: number;
  delayReason?: DelayReason;
  cancellationReason?: string;
  baseFare: number;
  economySeatsAvailable: number;
  businessSeatsAvailable: number;
  firstClassSeatsAvailable: number;
  totalSeatsAvailable: number;
}

export interface FlightTurnaround {
  id: number;
  flightId: number;
  flightNumber: string;
  aircraftId: number;
  aircraftRegistration: string;
  gateId?: number;
  gateNumber: string;
  targetDepartureTime: string;
  cleaningCompleted: boolean;
  refuelingCompleted: boolean;
  cateringCompleted: boolean;
  baggageLoaded: boolean;
  boardingCommenced: boolean;
  completionPercentage: number;
  turnaroundNotes?: string;
}
