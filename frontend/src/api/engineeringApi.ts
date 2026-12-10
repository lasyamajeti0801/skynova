import apiClient from './client';
import {
  ApiResponse,
  AircraftTechLogEntry,
  AircraftRotablePart,
  CreateTechLogEntryRequest,
} from '../types';

export const engineeringApi = {
  createTechLogEntry: async (
    payload: CreateTechLogEntryRequest
  ): Promise<AircraftTechLogEntry> => {
    const response = await apiClient.post<ApiResponse<AircraftTechLogEntry>>(
      '/engineering/techlog',
      payload
    );
    return response.data.data;
  },

  getTechLogByAircraft: async (aircraftId: number): Promise<AircraftTechLogEntry[]> => {
    const response = await apiClient.get<ApiResponse<AircraftTechLogEntry[]>>(
      `/engineering/techlog/aircraft/${aircraftId}`
    );
    return response.data.data;
  },

  getOpenDeferrals: async (): Promise<AircraftTechLogEntry[]> => {
    const response = await apiClient.get<ApiResponse<AircraftTechLogEntry[]>>(
      '/engineering/techlog/open-deferrals'
    );
    return response.data.data;
  },

  closeDeferral: async (
    logNumber: string,
    correctiveAction: string,
    engineerLicense: string
  ): Promise<AircraftTechLogEntry> => {
    const response = await apiClient.put<ApiResponse<AircraftTechLogEntry>>(
      `/engineering/techlog/${encodeURIComponent(logNumber)}/rectify?correctiveAction=${encodeURIComponent(correctiveAction)}&engineerLicense=${encodeURIComponent(engineerLicense)}`
    );
    return response.data.data;
  },

  getPartsByAircraft: async (aircraftId: number): Promise<AircraftRotablePart[]> => {
    const response = await apiClient.get<ApiResponse<AircraftRotablePart[]>>(
      `/engineering/parts/aircraft/${aircraftId}`
    );
    return response.data.data;
  },

  getUnserviceableParts: async (): Promise<AircraftRotablePart[]> => {
    const response = await apiClient.get<ApiResponse<AircraftRotablePart[]>>(
      '/engineering/parts/unserviceable'
    );
    return response.data.data;
  },
};
