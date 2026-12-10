import apiClient from './client';
import {
  ApiResponse,
  BaggageItem,
  BaggageTracking,
  CargoHoldWeightBalance,
  LostLuggageClaim,
  FilePirClaimRequest,
} from '../types';

export interface ScanBaggagePayload {
  tagOrRfid: string;
  status: string;
  scannedLocation: string;
  scannedBy?: string;
  comments?: string;
  cargoCompartment?: string;
}

export interface UpdatePirStatusPayload {
  status: string;
  compensationAmount?: number;
  comments?: string;
}

export const baggageApi = {
  trackBaggage: async (tagNumber: string): Promise<BaggageTracking> => {
    const response = await apiClient.get<ApiResponse<BaggageTracking>>(`/baggage/track/${tagNumber}`);
    return response.data.data;
  },

  getBaggageByPnr: async (pnr: string): Promise<BaggageItem[]> => {
    const response = await apiClient.get<ApiResponse<BaggageItem[]>>(`/baggage/booking/${pnr}`);
    return response.data.data;
  },

  scanBaggage: async (payload: ScanBaggagePayload): Promise<BaggageItem> => {
    const response = await apiClient.post<ApiResponse<BaggageItem>>('/baggage/scan', payload);
    return response.data.data;
  },

  calculateWeightBalance: async (flightId: number): Promise<CargoHoldWeightBalance> => {
    const response = await apiClient.get<ApiResponse<CargoHoldWeightBalance>>(`/weight-balance/flight/${flightId}`);
    return response.data.data;
  },

  filePirClaim: async (payload: FilePirClaimRequest): Promise<LostLuggageClaim> => {
    const response = await apiClient.post<ApiResponse<LostLuggageClaim>>('/lost-luggage/claim', payload);
    return response.data.data;
  },

  getPirClaim: async (pirReference: string): Promise<LostLuggageClaim> => {
    const response = await apiClient.get<ApiResponse<LostLuggageClaim>>(`/lost-luggage/claim/${pirReference}`);
    return response.data.data;
  },

  updatePirClaim: async (pirReference: string, payload: UpdatePirStatusPayload): Promise<LostLuggageClaim> => {
    const response = await apiClient.put<ApiResponse<LostLuggageClaim>>(`/lost-luggage/claim/${pirReference}`, payload);
    return response.data.data;
  },

  getClaimsByPnr: async (pnr: string): Promise<LostLuggageClaim[]> => {
    const response = await apiClient.get<ApiResponse<LostLuggageClaim[]>>(`/lost-luggage/booking/${pnr}`);
    return response.data.data;
  },
};
