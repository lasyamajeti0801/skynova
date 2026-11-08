export type AircraftStatus = 'AVAILABLE' | 'ASSIGNED' | 'IN_FLIGHT' | 'MAINTENANCE' | 'GROUNDED' | 'RETIRED';

export type CabinClass = 'ECONOMY' | 'PREMIUM_ECONOMY' | 'BUSINESS' | 'FIRST';

export type SeatType = 'WINDOW' | 'MIDDLE' | 'AISLE' | 'EMERGENCY_EXIT';

export interface AircraftModel {
  id: number;
  modelName: string;
  manufacturer: string;
  seatingCapacity: number;
  maxRangeKm: number;
  cruisingSpeedKmh: number;
}

export interface Aircraft {
  id: number;
  airlineId: number;
  airlineName: string;
  airlineIata: string;
  modelId: number;
  modelName: string;
  seatingCapacity: number;
  registrationNumber: string;
  status: AircraftStatus;
  manufactureDate: string;
  totalFlightHours: number;
  configuredSeatsCount: number;
}

export interface Seat {
  id: number;
  aircraftId: number;
  seatNumber: string;
  cabinClass: CabinClass;
  seatType: SeatType;
  active: boolean;
}
