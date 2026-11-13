import apiClient from './client';
import {
  ApiResponse,
  NavigationProcedure,
  CreateNavigationProcedureRequest,
  NavigationProcedureType,
} from '../types';

export const navigationApi = {
  getProceduresByAirport: async (airportId: number): Promise<NavigationProcedure[]> => {
    const response = await apiClient.get<ApiResponse<NavigationProcedure[]>>(
      `/navigation/procedures/${airportId}`
    );
    return response.data.data;
  },

  getProceduresByType: async (
    airportId: number,
    type: NavigationProcedureType
  ): Promise<NavigationProcedure[]> => {
    const response = await apiClient.get<ApiResponse<NavigationProcedure[]>>(
      `/navigation/procedures/${airportId}/type?type=${type}`
    );
    return response.data.data;
  },

  getProcedure: async (procedureId: number): Promise<NavigationProcedure> => {
    const response = await apiClient.get<ApiResponse<NavigationProcedure>>(
      `/navigation/procedure/${procedureId}`
    );
    return response.data.data;
  },

  createProcedure: async (
    payload: CreateNavigationProcedureRequest
  ): Promise<NavigationProcedure> => {
    const response = await apiClient.post<ApiResponse<NavigationProcedure>>(
      '/navigation/procedure',
      payload
    );
    return response.data.data;
  },
};
