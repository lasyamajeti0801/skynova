import { BookingStatus } from '../types/booking';

export function normalizePnr(raw: string): string {
  return raw.trim().toUpperCase().replace(/[^A-Z0-9]/g, '').slice(0, 6);
}

export function isActiveBooking(status: BookingStatus): boolean {
  return status === 'INITIATED' || status === 'CONFIRMED';
}
