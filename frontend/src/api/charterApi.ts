import apiClient from './client';
import {
  ApiResponse,
  CharterAircraft,
  CharterQuote,
  RequestCharterQuoteRequest,
} from '../types';

export const charterApi = {
  getFleet: async (): Promise<CharterAircraft[]> => {
    const response = await apiClient.get<ApiResponse<CharterAircraft[]>>('/charter/fleet');
    return response.data.data;
  },

  createQuote: async (payload: RequestCharterQuoteRequest): Promise<CharterQuote> => {
    const response = await apiClient.post<ApiResponse<CharterQuote>>('/charter/quotes', payload);
    return response.data.data;
  },

  getQuote: async (quoteNumber: string): Promise<CharterQuote> => {
    const response = await apiClient.get<ApiResponse<CharterQuote>>(`/charter/quotes/${quoteNumber}`);
    return response.data.data;
  },

  acceptQuote: async (quoteNumber: string): Promise<CharterQuote> => {
    const response = await apiClient.post<ApiResponse<CharterQuote>>(`/charter/quotes/${quoteNumber}/accept`);
    return response.data.data;
  },

  getQuotesByClient: async (email: string): Promise<CharterQuote[]> => {
    const response = await apiClient.get<ApiResponse<CharterQuote[]>>(`/charter/quotes/client?email=${encodeURIComponent(email)}`);
    return response.data.data;
  },
};
