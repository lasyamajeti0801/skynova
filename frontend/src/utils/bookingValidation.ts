import { Passenger } from '../types/booking';

export function isValidPnr(pnr: string): boolean {
  return /^[A-Z0-9]{6}$/.test(pnr.trim().toUpperCase());
}

export function hasCompletePassengerNames(passengers: Passenger[]): boolean {
  return passengers.length > 0 && passengers.every((p) => p.firstName.trim().length > 0 && p.lastName.trim().length > 0);
}
