export type DispatchStatus =
  | 'DRAFT'
  | 'FILED'
  | 'ACCEPTED_BY_CAPTAIN'
  | 'EN_ROUTE'
  | 'CLOSED';

export type FlightCategory = 'VFR' | 'MVFR' | 'IFR' | 'LIFR';

export type NotamSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export interface FlightWaypoint {
  id: number;
  sequenceOrder: number;
  waypointIdent: string;
  airway?: string;
  latitude: number;
  longitude: number;
  flightLevel: string;
  windComponentKts: number;
  temperatureCelsius: number;
}

export interface OperationalFlightPlan {
  id: number;
  flightId: number;
  flightNumber: string;
  originIata: string;
  destinationIata: string;
  ofpNumber: string;
  plannedFlightLevel: string;
  costIndex: number;
  tripFuelKg: number;
  contingencyFuelKg: number;
  alternateFuelKg: number;
  finalReserveFuelKg: number;
  extraHoldingFuelKg: number;
  blockFuelKg: number;
  alternateAirportIata: string;
  etopsRuleMinutes: number;
  dispatcherName: string;
  dispatchStatus: DispatchStatus;
  captainSignature?: string;
  waypoints?: FlightWaypoint[];
}

export interface AviationWeatherReport {
  id: number;
  airportIata: string;
  reportType: string;
  rawText: string;
  flightCategory: FlightCategory;
  flightCategoryDescription: string;
  windDirectionDegrees?: number;
  windSpeedKnots?: number;
  windGustKnots?: number;
  visibilityStatuteMiles?: number;
  altimeterHpa?: number;
  temperatureC?: number;
  dewpointC?: number;
  observationTime: string;
}

export interface NotamAdvisory {
  id: number;
  notamKey: string;
  airportIata: string;
  qCode?: string;
  subject: string;
  description: string;
  effectiveFrom: string;
  effectiveTo: string;
  severity: NotamSeverity;
}

export interface DispatchBriefingPackage {
  flightPlan?: OperationalFlightPlan;
  originWeather: AviationWeatherReport;
  destinationWeather: AviationWeatherReport;
  alternateWeather: AviationWeatherReport;
  activeNotams: NotamAdvisory[];
}

export interface GenerateOfpRequest {
  flightId: number;
  plannedFlightLevel: string;
  costIndex: number;
  tripFuelKg: number;
  alternateAirportIata: string;
  etopsRuleMinutes: number;
  extraHoldingFuelKg?: number;
}
