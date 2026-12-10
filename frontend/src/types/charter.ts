export type CharterQuoteStatus = 'PROPOSED' | 'ACCEPTED' | 'CONFIRMED' | 'COMPLETED' | 'CANCELLED';

export interface CharterAircraft {
  id: number;
  tailNumber: string;
  aircraftModel: string;
  cabinSeatingCapacity: number;
  hourlyCharterRate: number;
  rangeNauticalMiles: number;
  homeBaseAirportId: number;
  homeBaseIata: string;
  isAvailable: boolean;
}

export interface CharterQuote {
  id: number;
  quoteNumber: string;
  clientName: string;
  clientEmail: string;
  charterAircraftId: number;
  aircraftModel: string;
  tailNumber: string;
  departureAirportId: number;
  departureIata: string;
  arrivalAirportId: number;
  arrivalIata: string;
  flightDate: string;
  flightHoursEstimated: number;
  baseCharterCost: number;
  fboHandlingFees: number;
  gourmetCateringFees: number;
  totalCharterPrice: number;
  quoteStatus: CharterQuoteStatus;
}

export interface RequestCharterQuoteRequest {
  clientName: string;
  clientEmail: string;
  charterAircraftId: number;
  departureAirportId: number;
  arrivalAirportId: number;
  flightDate: string;
  flightHoursEstimated: number;
}
