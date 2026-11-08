import apiClient from './client';
import { ApiResponse, PageResponse, Aircraft, AircraftModel, Seat } from '../types';

export const aircraftApi = {
  getAll: async (page = 0, size = 20): Promise<PageResponse<Aircraft>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<Aircraft>>>(`/aircraft?page=${page}&size=${size}`);
    return response.data.data;
  },

  getByAirline: async (airlineId: number): Promise<Aircraft[]> => {
    const response = await apiClient.get<ApiResponse<Aircraft[]>>(`/aircraft/airline/${airlineId}`);
    return response.data.data;
  },

  getById: async (id: number): Promise<Aircraft> => {
    const response = await apiClient.get<ApiResponse<Aircraft>>(`/aircraft/${id}`);
    return response.data.data;
  },

  create: async (data: Partial<Aircraft>): Promise<Aircraft> => {
    const response = await apiClient.post<ApiResponse<Aircraft>>('/aircraft', data);
    return response.data.data;
  },

  updateStatus: async (id: number, status: string): Promise<Aircraft> => {
    const response = await apiClient.patch<ApiResponse<Aircraft>>(`/aircraft/${id}/status?status=${status}`);
    return response.data.data;
  },

  getModels: async (): Promise<AircraftModel[]> => {
    const response = await apiClient.get<ApiResponse<AircraftModel[]>>('/aircraft/models');
    return response.data.data;
  },

  getSeats: async (aircraftId: number): Promise<Seat[]> => {
    const response = await apiClient.get<ApiResponse<Seat[]>>(`/aircraft/${aircraftId}/seats`);
    return response.data.data;
  },

  generateSeats: async (payload: {
    aircraftId: number;
    firstClassRows: number;
    businessRows: number;
    premiumEconomyRows: number;
    economyRows: number;
  }): Promise<Seat[]> => {
    const response = await apiClient.post<ApiResponse<Seat[]>>('/aircraft/seats/generate', payload);
    return response.data.data;
  },
};
