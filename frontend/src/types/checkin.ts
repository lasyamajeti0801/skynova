export type CheckInStatus = 'CHECKED_IN' | 'BOARDED' | 'CANCELLED';

export interface CheckInRequest {
  pnr: string;
  flightId: number;
  passengerId: number;
  seatId?: number;
  baggageCount: number;
  baggageWeightKg: number;
}

export interface CheckInResponse {
  checkInId: number;
  pnr: string;
  passengerName: string;
  flightNumber: string;
  originIata: string;
  destinationIata: string;
  seatNumber: string;
  sequenceNumber: number;
  boardingPassId: number;
  boardingPassNumber: string;
  barcodePayload: string;
  boardingTime: string;
  gateClosingTime: string;
  gateNumber: string;
  boardingGroup: string;
}

export interface BoardingPass {
  id: number;
  boardingPassNumber: string;
  pnr: string;
  passengerName: string;
  flightNumber: string;
  airlineName: string;
  airlineIata: string;
  originIata: string;
  originCity: string;
  destinationIata: string;
  destinationCity: string;
  seatNumber: string;
  cabinClass: string;
  sequenceNumber: number;
  boardingGroup: string;
  gateNumber: string;
  scheduledDepartureTime: string;
  boardingTime: string;
  gateClosingTime: string;
  barcodeData: string;
  electronicTicketNumber: string;
  baggageCount: number;
}

export interface GateScanRequest {
  barcodePayload: string;
  gateId?: number;
  scannedBy?: string;
}

export interface GateScanResponse {
  success: boolean;
  passengerName: string;
  flightNumber: string;
  seatNumber: string;
  sequenceNumber: number;
  boardingGroup: string;
  status: string;
  scanTime: string;
  message: string;
}

export interface ManifestPassengerItem {
  checkInId: number;
  passengerName: string;
  seatNumber: string;
  sequenceNumber: number;
  checkInStatus: string;
  boardingGroup: string;
}

export interface BoardingManifest {
  flightId: number;
  flightNumber: string;
  totalCheckedIn: number;
  totalBoarded: number;
  remainingToBoard: number;
  boardingCompletionRate: number;
  passengers: ManifestPassengerItem[];
}
