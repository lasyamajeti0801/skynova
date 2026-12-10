import apiClient from './client';
import {
  ApiResponse,
  AircraftTurnaroundSchedule,
  UpdateTurnaroundMilestoneRequest,
  GroundSupportEquipment,
  AircraftDeicingLog,
  RecordDeicingRequest,
} from '../types';

export const rampApi = {
  getTurnaround: async (flightId: number): Promise<AircraftTurnaroundSchedule> => {
    const response = await apiClient.get<ApiResponse<AircraftTurnaroundSchedule>>(
      `/ramp/turnaround/${flightId}`
    );
    return response.data.data;
  },

  updateMilestones: async (
    payload: UpdateTurnaroundMilestoneRequest
  ): Promise<AircraftTurnaroundSchedule> => {
    const response = await apiClient.put<ApiResponse<AircraftTurnaroundSchedule>>(
      '/ramp/turnaround/milestones',
      payload
    );
    return response.data.data;
  },

  getGse: async (airportId: number): Promise<GroundSupportEquipment[]> => {
    const response = await apiClient.get<ApiResponse<GroundSupportEquipment[]>>(
      `/ramp/gse/${airportId}`
    );
    return response.data.data;
  },

  assignGse: async (gseCode: string, gate?: string): Promise<GroundSupportEquipment> => {
    const query = gate ? `?gate=${encodeURIComponent(gate)}` : '';
    const response = await apiClient.put<ApiResponse<GroundSupportEquipment>>(
      `/ramp/gse/assign?gseCode=${encodeURIComponent(gseCode)}${query}`
    );
    return response.data.data;
  },

  recordDeicing: async (payload: RecordDeicingRequest): Promise<AircraftDeicingLog> => {
    const response = await apiClient.post<ApiResponse<AircraftDeicingLog>>(
      '/ramp/deicing',
      payload
    );
    return response.data.data;
  },

  getDeicingLogs: async (flightId: number): Promise<AircraftDeicingLog[]> => {
    const response = await apiClient.get<ApiResponse<AircraftDeicingLog[]>>(
      `/ramp/deicing/${flightId}`
    );
    return response.data.data;
  },
};
