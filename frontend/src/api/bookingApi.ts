import apiClient from './client';
import { ApiResponse, PageResponse, Booking, BookingDetail, SeatMapItem, LockSeatResponse, Passenger } from '../types';

export interface CreateBookingPayload {
  flightIds: number[];
  cabinClass: string;
  contactEmail: string;
  contactPhone: string;
  passengers: Passenger[];
}

export const bookingApi = {
  create: async (payload: CreateBookingPayload): Promise<Booking> => {
    const response = await apiClient.post<ApiResponse<Booking>>('/bookings', payload);
    return response.data.data;
  },

  getByPnr: async (pnr: string): Promise<BookingDetail> => {
    const response = await apiClient.get<ApiResponse<BookingDetail>>(`/bookings/${pnr.toUpperCase().trim()}`);
    return response.data.data;
  },

  getMyBookings: async (page = 0, size = 10): Promise<PageResponse<Booking>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<Booking>>>(`/bookings/my-bookings?page=${page}&size=${size}`);
    return response.data.data;
  },

  confirm: async (pnr: string): Promise<Booking> => {
    const response = await apiClient.post<ApiResponse<Booking>>(`/bookings/${pnr.toUpperCase().trim()}/confirm`);
    return response.data.data;
  },

  cancel: async (pnr: string, reason?: string): Promise<Booking> => {
    const response = await apiClient.post<ApiResponse<Booking>>(
      `/bookings/${pnr.toUpperCase().trim()}/cancel?reason=${encodeURIComponent(reason || 'Customer request')}`
    );
    return response.data.data;
  },

  // Seat Selection & Locking
  getSeatMap: async (flightId: number): Promise<SeatMapItem[]> => {
    const response = await apiClient.get<ApiResponse<SeatMapItem[]>>(`/seats/flight/${flightId}`);
    return response.data.data;
  },

  lockSeat: async (flightId: number, seatId: number, passengerId: number, bookingId?: number): Promise<LockSeatResponse> => {
    const response = await apiClient.post<ApiResponse<LockSeatResponse>>('/seats/lock', {
      flightId,
      seatId,
      passengerId,
      bookingId,
    });
    return response.data.data;
  },

  releaseSeatLock: async (flightId: number, seatId: number): Promise<void> => {
    await apiClient.delete(`/seats/flight/${flightId}/seat/${seatId}/lock`);
  },
};
