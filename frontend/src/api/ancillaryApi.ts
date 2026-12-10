import apiClient from './client';
import {
  ApiResponse,
  AncillaryItem,
  BookingAncillaryOrder,
  InflightMealOption,
  WifiAccessPass,
  CarbonOffsetContribution,
  AddAncillaryOrderRequest,
  AncillaryCategory,
} from '../types';

export const ancillaryApi = {
  getCatalog: async (): Promise<AncillaryItem[]> => {
    const response = await apiClient.get<ApiResponse<AncillaryItem[]>>('/ancillary/catalog');
    return response.data.data;
  },

  getCatalogByCategory: async (category: AncillaryCategory): Promise<AncillaryItem[]> => {
    const response = await apiClient.get<ApiResponse<AncillaryItem[]>>(
      `/ancillary/catalog/category/${category}`
    );
    return response.data.data;
  },

  getMeals: async (): Promise<InflightMealOption[]> => {
    const response = await apiClient.get<ApiResponse<InflightMealOption[]>>('/ancillary/meals');
    return response.data.data;
  },

  addOrder: async (payload: AddAncillaryOrderRequest): Promise<BookingAncillaryOrder> => {
    const response = await apiClient.post<ApiResponse<BookingAncillaryOrder>>(
      '/ancillary/order',
      payload
    );
    return response.data.data;
  },

  getOrdersByBooking: async (bookingId: number): Promise<BookingAncillaryOrder[]> => {
    const response = await apiClient.get<ApiResponse<BookingAncillaryOrder[]>>(
      `/ancillary/booking/${bookingId}`
    );
    return response.data.data;
  },

  issueWifiPass: async (
    bookingId: number,
    flightId: number,
    planName: string
  ): Promise<WifiAccessPass> => {
    const response = await apiClient.post<ApiResponse<WifiAccessPass>>(
      `/ancillary/wifi/issue?bookingId=${bookingId}&flightId=${flightId}&planName=${encodeURIComponent(
        planName
      )}`
    );
    return response.data.data;
  },

  contributeCarbonOffset: async (
    bookingId: number,
    flightId: number,
    co2Kg: number
  ): Promise<CarbonOffsetContribution> => {
    const response = await apiClient.post<ApiResponse<CarbonOffsetContribution>>(
      `/ancillary/carbon-offset?bookingId=${bookingId}&flightId=${flightId}&co2Kg=${co2Kg}`
    );
    return response.data.data;
  },
};
