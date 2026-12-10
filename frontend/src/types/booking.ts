import { Flight } from './flight';
import { CabinClass, SeatType } from './aircraft';

export type BookingStatus = 'INITIATED' | 'CONFIRMED' | 'CANCELLED' | 'REFUNDED';

export type PassengerType = 'ADULT' | 'CHILD' | 'INFANT';

export interface Passenger {
  id?: number;
  title: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  gender: string;
  passportNumber?: string;
  passportExpiry?: string;
  nationality?: string;
  passengerType: PassengerType;
  selectedSeatId?: number;
  selectedSeatNumber?: string;
}

export interface Booking {
  id: number;
  pnr: string;
  contactEmail: string;
  contactPhone: string;
  bookingStatus: BookingStatus;
  totalAmount: number;
  currency: string;
  bookingReference: string;
  passengerCount: number;
  flightNumbers: string[];
  createdAt: string;
}

export interface BookingDetail {
  id: number;
  pnr: string;
  contactEmail: string;
  contactPhone: string;
  bookingStatus: BookingStatus;
  totalAmount: number;
  currency: string;
  bookingReference: string;
  passengers: Passenger[];
  flights: Flight[];
  createdAt: string;
}

export interface SeatMapItem {
  seatId: number;
  seatNumber: string;
  cabinClass: CabinClass;
  seatType: SeatType;
  status: 'AVAILABLE' | 'LOCKED' | 'OCCUPIED';
  seatPrice: number;
}

export interface LockSeatResponse {
  success: boolean;
  seatId: number;
  seatNumber: string;
  lockExpirationTime: string;
  seatPrice: number;
  message: string;
}
