import apiClient from './client';
import {
  ApiResponse,
  CustomerReview,
  SubmitReviewRequest,
  FlightRatingSummary,
  AviationNpsSummary,
} from '../types';

export const feedbackApi = {
  submitReview: async (payload: SubmitReviewRequest): Promise<CustomerReview> => {
    const response = await apiClient.post<ApiResponse<CustomerReview>>('/feedback', payload);
    return response.data.data;
  },

  getReviewsByFlight: async (flightId: number): Promise<CustomerReview[]> => {
    const response = await apiClient.get<ApiResponse<CustomerReview[]>>(`/feedback/flight/${flightId}`);
    return response.data.data;
  },

  getFlightRatingSummary: async (flightId: number): Promise<FlightRatingSummary> => {
    const response = await apiClient.get<ApiResponse<FlightRatingSummary>>(
      `/feedback/flight/${flightId}/summary`
    );
    return response.data.data;
  },

  getAirlineNpsSummary: async (): Promise<AviationNpsSummary> => {
    const response = await apiClient.get<ApiResponse<AviationNpsSummary>>('/feedback/nps');
    return response.data.data;
  },
};
