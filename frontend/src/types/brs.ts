export type BrsCheckpointType =
  | 'CHECK_IN'
  | 'EDS_SCREENING'
  | 'MAKEUP_AREA'
  | 'CONTAINER_LOADED'
  | 'RAMP_TUG'
  | 'AIRCRAFT_BULK_LOADED'
  | 'ARRIVALS_CAROUSEL';

export interface BaggageTrackingScanEvent {
  id: number;
  baggageId: number;
  tagNumber: string;
  trackingCheckpoint: BrsCheckpointType;
  checkpointDescription: string;
  scannerDeviceId: string;
  scanTimestamp: string;
  locationRef: string;
  isSecurityCleared: boolean;
}

export interface SecurityScreeningLane {
  id: number;
  airportId: number;
  airportIata: string;
  laneIdentifier: string;
  edsScannerModel: string;
  screeningThroughputBagsPerHour: number;
  isOperational: boolean;
}

export interface RecordBaggageScanRequest {
  baggageId: number;
  trackingCheckpoint: BrsCheckpointType;
  scannerDeviceId: string;
  locationRef: string;
  isSecurityCleared?: boolean;
}
