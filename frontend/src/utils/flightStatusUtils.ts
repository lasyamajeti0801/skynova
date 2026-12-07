import { FlightStatus } from '../types/flight';

export const FLIGHT_STATUS_LABELS: Record<FlightStatus, string> = {
  SCHEDULED: 'Scheduled',
  BOARDING: 'Boarding',
  DEPARTED: 'Departed',
  IN_AIR: 'In Air',
  LANDED: 'Landed',
  DELAYED: 'Delayed',
  CANCELLED: 'Cancelled',
  COMPLETED: 'Completed',
};

export function isFlightDisrupted(status: FlightStatus): boolean {
  return status === 'DELAYED' || status === 'CANCELLED';
}
