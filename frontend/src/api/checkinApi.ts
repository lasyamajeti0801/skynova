import apiClient from './client';
import {
  ApiResponse,
  CheckInRequest,
  CheckInResponse,
  BoardingPass,
  GateScanRequest,
  GateScanResponse,
  BoardingManifest,
} from '../types';

export const checkinApi = {
  checkIn: async (payload: CheckInRequest): Promise<CheckInResponse> => {
    const response = await apiClient.post<ApiResponse<CheckInResponse>>('/checkin', payload);
    return response.data.data;
  },

  getBoardingPasses: async (pnr: string): Promise<BoardingPass[]> => {
    const response = await apiClient.get<ApiResponse<BoardingPass[]>>(`/checkin/booking/${pnr}`);
    return response.data.data;
  },

  getBoardingPassByNumber: async (boardingPassNumber: string): Promise<BoardingPass> => {
    const response = await apiClient.get<ApiResponse<BoardingPass>>(`/boarding-pass/${boardingPassNumber}`);
    return response.data.data;
  },

  scanGate: async (payload: GateScanRequest): Promise<GateScanResponse> => {
    const response = await apiClient.post<ApiResponse<GateScanResponse>>('/gate-boarding/scan', payload);
    return response.data.data;
  },

  getManifest: async (flightId: number): Promise<BoardingManifest> => {
    const response = await apiClient.get<ApiResponse<BoardingManifest>>(`/gate-boarding/manifest/${flightId}`);
    return response.data.data;
  },
};
