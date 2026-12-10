import apiClient from './client';
import { ApiResponse, PageResponse, Flight, Route, FlightTurnaround } from '../types';

export const flightApi = {
  getAll: async (page = 0, size = 20): Promise<PageResponse<Flight>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<Flight>>>(`/flights?page=${page}&size=${size}`);
    return response.data.data;
  },

  getById: async (id: number): Promise<Flight> => {
    const response = await apiClient.get<ApiResponse<Flight>>(`/flights/${id}`);
    return response.data.data;
  },

  search: async (origin: string, destination: string, startDate: string, endDate: string): Promise<Flight[]> => {
    const response = await apiClient.get<ApiResponse<Flight[]>>(
      `/flights/search?origin=${encodeURIComponent(origin)}&destination=${encodeURIComponent(destination)}&startDate=${encodeURIComponent(startDate)}&endDate=${encodeURIComponent(endDate)}`
    );
    return response.data.data;
  },

  getRadar: async (airportId: number): Promise<Flight[]> => {
    const response = await apiClient.get<ApiResponse<Flight[]>>(`/flights/radar/${airportId}`);
    return response.data.data;
  },

  schedule: async (data: Partial<Flight>): Promise<Flight> => {
    const response = await apiClient.post<ApiResponse<Flight>>('/flights/schedule', data);
    return response.data.data;
  },

  updateStatus: async (id: number, targetStatus: string, remarks?: string): Promise<Flight> => {
    const response = await apiClient.patch<ApiResponse<Flight>>(`/flights/${id}/status`, {
      targetStatus,
      remarks,
    });
    return response.data.data;
  },

  recordDelay: async (id: number, delayMinutes: number, delayReason: string, remarks?: string): Promise<Flight> => {
    const response = await apiClient.post<ApiResponse<Flight>>(`/flights/${id}/delay`, {
      delayMinutes,
      delayReason,
      remarks,
    });
    return response.data.data;
  },

  assignGate: async (flightId: number, departureGateId?: number, arrivalGateId?: number): Promise<Flight> => {
    const response = await apiClient.post<ApiResponse<Flight>>('/flights/assign-gate', {
      flightId,
      departureGateId,
      arrivalGateId,
    });
    return response.data.data;
  },

  cancel: async (id: number, reason: string): Promise<Flight> => {
    const response = await apiClient.post<ApiResponse<Flight>>(`/flights/${id}/cancel?reason=${encodeURIComponent(reason)}`);
    return response.data.data;
  },

  // Routes
  getAllRoutes: async (page = 0, size = 50): Promise<PageResponse<Route>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<Route>>>(`/routes?page=${page}&size=${size}`);
    return response.data.data;
  },

  createRoute: async (data: Partial<Route>): Promise<Route> => {
    const response = await apiClient.post<ApiResponse<Route>>('/routes', data);
    return response.data.data;
  },

  // Turnaround
  getTurnaround: async (flightId: number): Promise<FlightTurnaround> => {
    const response = await apiClient.get<ApiResponse<FlightTurnaround>>(`/turnaround/${flightId}`);
    return response.data.data;
  },

  updateTurnaround: async (flightId: number, milestones: Partial<FlightTurnaround>): Promise<FlightTurnaround> => {
    const response = await apiClient.patch<ApiResponse<FlightTurnaround>>(`/turnaround/${flightId}`, milestones);
    return response.data.data;
  },
};
