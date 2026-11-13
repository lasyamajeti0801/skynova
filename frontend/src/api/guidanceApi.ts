import apiClient from './client';
import {
  ApiResponse,
  AerodromeSurfaceNode,
  AerodromeTaxiClearance,
  IssueTaxiClearanceRequest,
  TaxiClearanceStatus,
} from '../types';

export const guidanceApi = {
  getSurfaceNodes: async (airportId: number): Promise<AerodromeSurfaceNode[]> => {
    const response = await apiClient.get<ApiResponse<AerodromeSurfaceNode[]>>(
      `/guidance/nodes/${airportId}`
    );
    return response.data.data;
  },

  toggleStopBar: async (nodeId: number, illuminate: boolean): Promise<AerodromeSurfaceNode> => {
    const response = await apiClient.put<ApiResponse<AerodromeSurfaceNode>>(
      `/guidance/nodes/${nodeId}/stopbar?illuminate=${illuminate}`
    );
    return response.data.data;
  },

  issueClearance: async (payload: IssueTaxiClearanceRequest): Promise<AerodromeTaxiClearance> => {
    const response = await apiClient.post<ApiResponse<AerodromeTaxiClearance>>(
      '/guidance/clearance',
      payload
    );
    return response.data.data;
  },

  updateClearanceStatus: async (
    clearanceCode: string,
    status: TaxiClearanceStatus
  ): Promise<AerodromeTaxiClearance> => {
    const response = await apiClient.put<ApiResponse<AerodromeTaxiClearance>>(
      `/guidance/clearance/status?clearanceCode=${encodeURIComponent(clearanceCode)}&status=${status}`
    );
    return response.data.data;
  },

  getClearancesByFlight: async (flightId: number): Promise<AerodromeTaxiClearance[]> => {
    const response = await apiClient.get<ApiResponse<AerodromeTaxiClearance[]>>(
      `/guidance/clearance/flight/${flightId}`
    );
    return response.data.data;
  },
};
