import apiClient from './client';
import {
  ApiResponse,
  OperationalFlightPlan,
  AviationWeatherReport,
  NotamAdvisory,
  DispatchBriefingPackage,
  GenerateOfpRequest,
} from '../types';

export const dispatchApi = {
  generateOfp: async (payload: GenerateOfpRequest): Promise<OperationalFlightPlan> => {
    const response = await apiClient.post<ApiResponse<OperationalFlightPlan>>(
      '/dispatch/ofp',
      payload
    );
    return response.data.data;
  },

  getOfpByFlight: async (flightId: number): Promise<OperationalFlightPlan> => {
    const response = await apiClient.get<ApiResponse<OperationalFlightPlan>>(
      `/dispatch/ofp/${flightId}`
    );
    return response.data.data;
  },

  signOfp: async (flightId: number, captainName?: string): Promise<OperationalFlightPlan> => {
    const url = captainName
      ? `/dispatch/ofp/${flightId}/sign?captainName=${encodeURIComponent(captainName)}`
      : `/dispatch/ofp/${flightId}/sign`;
    const response = await apiClient.post<ApiResponse<OperationalFlightPlan>>(url);
    return response.data.data;
  },

  getBriefingPackage: async (flightId: number): Promise<DispatchBriefingPackage> => {
    const response = await apiClient.get<ApiResponse<DispatchBriefingPackage>>(
      `/dispatch/briefing/${flightId}`
    );
    return response.data.data;
  },

  getWeather: async (airportIata: string): Promise<AviationWeatherReport> => {
    const response = await apiClient.get<ApiResponse<AviationWeatherReport>>(
      `/dispatch/weather/${airportIata}`
    );
    return response.data.data;
  },

  getNotams: async (airportIata: string): Promise<NotamAdvisory[]> => {
    const response = await apiClient.get<ApiResponse<NotamAdvisory[]>>(
      `/dispatch/notams/${airportIata}`
    );
    return response.data.data;
  },
};
