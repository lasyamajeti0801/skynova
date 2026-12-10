import apiClient from './client';
import {
  ApiResponse,
  SafFuelDepot,
  FlightEmissionsCorsiaRecord,
  CarbonOffsetProject,
  RecordFlightEmissionsRequest,
} from '../types';

export const sustainabilityApi = {
  getSafDepots: async (airportId: number): Promise<SafFuelDepot[]> => {
    const response = await apiClient.get<ApiResponse<SafFuelDepot[]>>(
      `/sustainability/saf/depots/${airportId}`
    );
    return response.data.data;
  },

  recordEmissions: async (
    payload: RecordFlightEmissionsRequest
  ): Promise<FlightEmissionsCorsiaRecord> => {
    const response = await apiClient.post<ApiResponse<FlightEmissionsCorsiaRecord>>(
      '/sustainability/emissions',
      payload
    );
    return response.data.data;
  },

  getEmissionsByFlight: async (flightId: number): Promise<FlightEmissionsCorsiaRecord> => {
    const response = await apiClient.get<ApiResponse<FlightEmissionsCorsiaRecord>>(
      `/sustainability/emissions/flight/${flightId}`
    );
    return response.data.data;
  },

  getOffsetProjects: async (): Promise<CarbonOffsetProject[]> => {
    const response = await apiClient.get<ApiResponse<CarbonOffsetProject[]>>(
      '/sustainability/offsets/projects'
    );
    return response.data.data;
  },
};
