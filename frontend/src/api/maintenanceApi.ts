import apiClient from './client';
import {
  ApiResponse,
  MaintenanceLog,
  CreateMaintenanceLogRequest,
  CloseMaintenanceLogRequest,
  AirworthinessCheckResult,
} from '../types';

export const maintenanceApi = {
  createLog: async (payload: CreateMaintenanceLogRequest): Promise<MaintenanceLog> => {
    const response = await apiClient.post<ApiResponse<MaintenanceLog>>('/maintenance/logs', payload);
    return response.data.data;
  },

  closeLog: async (logNumber: string, payload: CloseMaintenanceLogRequest): Promise<MaintenanceLog> => {
    const response = await apiClient.put<ApiResponse<MaintenanceLog>>(`/maintenance/logs/${logNumber}/close`, payload);
    return response.data.data;
  },

  getLogByNumber: async (logNumber: string): Promise<MaintenanceLog> => {
    const response = await apiClient.get<ApiResponse<MaintenanceLog>>(`/maintenance/logs/${logNumber}`);
    return response.data.data;
  },

  getLogsByAircraft: async (aircraftId: number): Promise<MaintenanceLog[]> => {
    const response = await apiClient.get<ApiResponse<MaintenanceLog[]>>(`/maintenance/aircraft/${aircraftId}`);
    return response.data.data;
  },

  checkAirworthiness: async (aircraftId: number): Promise<AirworthinessCheckResult> => {
    const response = await apiClient.get<ApiResponse<AirworthinessCheckResult>>(
      `/maintenance/airworthiness/${aircraftId}`
    );
    return response.data.data;
  },
};
