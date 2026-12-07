import { SeatMapItem } from '../types/booking';

export function countAvailableSeats(seats: SeatMapItem[]): number {
  return seats.filter((s) => s.status === 'AVAILABLE').length;
}

export function totalSelectedSeatPrice(seats: SeatMapItem[]): number {
  return seats.reduce((sum, s) => sum + s.seatPrice, 0);
}
