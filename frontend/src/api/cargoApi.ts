import apiClient from './client';
import {
  ApiResponse,
  AirWaybill,
  UnitLoadDevice,
  CargoUldManifestItem,
  CreateAirWaybillRequest,
  AssignCargoToUldRequest,
  AwbStatus,
} from '../types';

export const cargoApi = {
  bookAirWaybill: async (payload: CreateAirWaybillRequest): Promise<AirWaybill> => {
    const response = await apiClient.post<ApiResponse<AirWaybill>>('/cargo/awb', payload);
    return response.data.data;
  },

  getAwbByNumber: async (awbNumber: string): Promise<AirWaybill> => {
    const response = await apiClient.get<ApiResponse<AirWaybill>>(`/cargo/awb/${awbNumber}`);
    return response.data.data;
  },

  getAwbsByFlight: async (flightId: number): Promise<AirWaybill[]> => {
    const response = await apiClient.get<ApiResponse<AirWaybill[]>>(`/cargo/awb/flight/${flightId}`);
    return response.data.data;
  },

  getUldsByAirport: async (airportId: number): Promise<UnitLoadDevice[]> => {
    const response = await apiClient.get<ApiResponse<UnitLoadDevice[]>>(`/cargo/ulds/airport/${airportId}`);
    return response.data.data;
  },

  loadCargoIntoUld: async (payload: AssignCargoToUldRequest): Promise<CargoUldManifestItem> => {
    const response = await apiClient.post<ApiResponse<CargoUldManifestItem>>('/cargo/ulds/load', payload);
    return response.data.data;
  },

  getUldManifest: async (uldId: number): Promise<CargoUldManifestItem[]> => {
    const response = await apiClient.get<ApiResponse<CargoUldManifestItem[]>>(`/cargo/ulds/${uldId}/manifest`);
    return response.data.data;
  },

  updateAwbStatus: async (awbId: number, status: AwbStatus): Promise<AirWaybill> => {
    const response = await apiClient.put<ApiResponse<AirWaybill>>(`/cargo/awb/${awbId}/status?status=${status}`);
    return response.data.data;
  },
};
