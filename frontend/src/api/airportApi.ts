import apiClient from './client';
import { ApiResponse, PageResponse, Airport, Terminal, Gate, Runway } from '../types';

export const airportApi = {
  getAll: async (page = 0, size = 20): Promise<PageResponse<Airport>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<Airport>>>(`/airports?page=${page}&size=${size}`);
    return response.data.data;
  },

  search: async (query: string): Promise<PageResponse<Airport>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<Airport>>>(`/airports/search?query=${encodeURIComponent(query)}`);
    return response.data.data;
  },

  getByIata: async (iataCode: string): Promise<Airport> => {
    const response = await apiClient.get<ApiResponse<Airport>>(`/airports/${iataCode}`);
    return response.data.data;
  },

  create: async (data: Partial<Airport>): Promise<Airport> => {
    const response = await apiClient.post<ApiResponse<Airport>>('/airports', data);
    return response.data.data;
  },

  getTerminals: async (airportId: number): Promise<Terminal[]> => {
    const response = await apiClient.get<ApiResponse<Terminal[]>>(`/airports/${airportId}/terminals`);
    return response.data.data;
  },

  getGates: async (airportId: number): Promise<Gate[]> => {
    const response = await apiClient.get<ApiResponse<Gate[]>>(`/airports/${airportId}/gates`);
    return response.data.data;
  },

  updateGateStatus: async (gateId: number, status: string): Promise<Gate> => {
    const response = await apiClient.patch<ApiResponse<Gate>>(`/airports/gates/${gateId}/status?status=${status}`);
    return response.data.data;
  },

  getRunways: async (airportId: number): Promise<Runway[]> => {
    const response = await apiClient.get<ApiResponse<Runway[]>>(`/airports/${airportId}/runways`);
    return response.data.data;
  },
};
