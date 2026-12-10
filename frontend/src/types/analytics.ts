export interface ExecutiveKpiSummary {
  totalFlights: number;
  completedFlights: number;
  delayedFlights: number;
  cancelledFlights: number;
  onTimePerformancePercentage: number;
  averageLoadFactorPercentage: number;
  totalRevenue: number;
  totalRefunds: number;
  netRevenue: number;
  totalPassengersCarried: number;
  totalCheckedBaggage: number;
  totalLostBaggageClaims: number;
  baggageMishandlingRate: number;
  totalAircraft: number;
  airworthyAircraft: number;
  fleetAvailabilityPercentage: number;
  netPromoterScore: number;
}

export interface RouteAnalytics {
  routeId: number;
  routeCode: string;
  originIata: string;
  originCity: string;
  destinationIata: string;
  destinationCity: string;
  totalFlights: number;
  totalPassengers: number;
  averageLoadFactorPercentage: number;
  totalRevenue: number;
}
