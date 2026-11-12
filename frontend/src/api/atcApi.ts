import apiClient from './client';
import {
  ApiResponse,
  GroundMovementRadar,
  AirportTaxiwayNode,
  ApronMovementClearance,
  AcdmMilestone,
  AirportSlotAllocation,
  IssueClearanceRequest,
  UpdateAcdmRequest,
} from '../types';

export const atcApi = {
  getGroundRadar: async (airportId: number): Promise<GroundMovementRadar> => {
    const response = await apiClient.get<ApiResponse<GroundMovementRadar>>(
      `/atc/radar/${airportId}`
    );
    return response.data.data;
  },

  getTaxiways: async (airportId: number): Promise<AirportTaxiwayNode[]> => {
    const response = await apiClient.get<ApiResponse<AirportTaxiwayNode[]>>(
      `/atc/taxiways/${airportId}`
    );
    return response.data.data;
  },

  issueClearance: async (
    payload: IssueClearanceRequest
  ): Promise<ApronMovementClearance> => {
    const response = await apiClient.post<ApiResponse<ApronMovementClearance>>(
      '/atc/clearance',
      payload
    );
    return response.data.data;
  },

  getFlightClearances: async (
    flightId: number
  ): Promise<ApronMovementClearance[]> => {
    const response = await apiClient.get<ApiResponse<ApronMovementClearance[]>>(
      `/atc/clearances/flight/${flightId}`
    );
    return response.data.data;
  },

  getAcdmMilestones: async (flightId: number): Promise<AcdmMilestone> => {
    const response = await apiClient.get<ApiResponse<AcdmMilestone>>(
      `/atc/acdm/${flightId}`
    );
    return response.data.data;
  },

  updateAcdm: async (
    flightId: number,
    payload: UpdateAcdmRequest
  ): Promise<AcdmMilestone> => {
    const response = await apiClient.patch<ApiResponse<AcdmMilestone>>(
      `/atc/acdm/${flightId}`,
      payload
    );
    return response.data.data;
  },

  getSlots: async (
    airportId: number,
    season?: string
  ): Promise<AirportSlotAllocation[]> => {
    const url = season
      ? `/atc/slots/${airportId}?season=${encodeURIComponent(season)}`
      : `/atc/slots/${airportId}`;
    const response = await apiClient.get<ApiResponse<AirportSlotAllocation[]>>(url);
    return response.data.data;
  },
};
