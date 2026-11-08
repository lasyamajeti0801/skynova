import apiClient from './client';
import { ApiResponse, PageResponse, Airline, AirlineBranch } from '../types';

export const airlineApi = {
  getAll: async (page = 0, size = 20): Promise<PageResponse<Airline>> => {
    const response = await apiClient.get<ApiResponse<PageResponse<Airline>>>(`/airlines?page=${page}&size=${size}`);
    return response.data.data;
  },

  getByIata: async (iataCode: string): Promise<Airline> => {
    const response = await apiClient.get<ApiResponse<Airline>>(`/airlines/${iataCode}`);
    return response.data.data;
  },

  create: async (data: Partial<Airline>): Promise<Airline> => {
    const response = await apiClient.post<ApiResponse<Airline>>('/airlines', data);
    return response.data.data;
  },

  getBranches: async (airlineId: number): Promise<AirlineBranch[]> => {
    const response = await apiClient.get<ApiResponse<AirlineBranch[]>>(`/airlines/${airlineId}/branches`);
    return response.data.data;
  },
};
