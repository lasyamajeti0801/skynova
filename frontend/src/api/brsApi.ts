import apiClient from './client';
import {
  ApiResponse,
  BaggageTrackingScanEvent,
  RecordBaggageScanRequest,
  SecurityScreeningLane,
} from '../types';

export const brsApi = {
  recordScan: async (payload: RecordBaggageScanRequest): Promise<BaggageTrackingScanEvent> => {
    const response = await apiClient.post<ApiResponse<BaggageTrackingScanEvent>>(
      '/brs/scan',
      payload
    );
    return response.data.data;
  },

  getHistory: async (baggageId: number): Promise<BaggageTrackingScanEvent[]> => {
    const response = await apiClient.get<ApiResponse<BaggageTrackingScanEvent[]>>(
      `/brs/history/${baggageId}`
    );
    return response.data.data;
  },

  getScreeningLanes: async (airportId: number): Promise<SecurityScreeningLane[]> => {
    const response = await apiClient.get<ApiResponse<SecurityScreeningLane[]>>(
      `/brs/lanes/${airportId}`
    );
    return response.data.data;
  },
};
