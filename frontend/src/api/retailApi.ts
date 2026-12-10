import apiClient from './client';
import {
  ApiResponse,
  ConcessionStore,
  DutyFreeProduct,
  DutyFreeOrder,
  AirportLounge,
  LoungeAccessPass,
  CreateDutyFreeOrderRequest,
  PurchaseLoungePassRequest,
  ProductCategory,
} from '../types';

export const retailApi = {
  getStores: async (airportId: number): Promise<ConcessionStore[]> => {
    const response = await apiClient.get<ApiResponse<ConcessionStore[]>>(
      `/retail/stores/${airportId}`
    );
    return response.data.data;
  },

  getCatalog: async (): Promise<DutyFreeProduct[]> => {
    const response = await apiClient.get<ApiResponse<DutyFreeProduct[]>>(
      '/retail/duty-free/catalog'
    );
    return response.data.data;
  },

  getCatalogByCategory: async (category: ProductCategory): Promise<DutyFreeProduct[]> => {
    const response = await apiClient.get<ApiResponse<DutyFreeProduct[]>>(
      `/retail/duty-free/catalog/category/${category}`
    );
    return response.data.data;
  },

  createOrder: async (payload: CreateDutyFreeOrderRequest): Promise<DutyFreeOrder> => {
    const response = await apiClient.post<ApiResponse<DutyFreeOrder>>(
      '/retail/duty-free/order',
      payload
    );
    return response.data.data;
  },

  getOrdersByBooking: async (bookingId: number): Promise<DutyFreeOrder[]> => {
    const response = await apiClient.get<ApiResponse<DutyFreeOrder[]>>(
      `/retail/duty-free/orders/booking/${bookingId}`
    );
    return response.data.data;
  },

  getLounges: async (airportId: number): Promise<AirportLounge[]> => {
    const response = await apiClient.get<ApiResponse<AirportLounge[]>>(
      `/retail/lounges/${airportId}`
    );
    return response.data.data;
  },

  purchasePass: async (payload: PurchaseLoungePassRequest): Promise<LoungeAccessPass> => {
    const response = await apiClient.post<ApiResponse<LoungeAccessPass>>(
      '/retail/lounges/pass',
      payload
    );
    return response.data.data;
  },

  checkInLounge: async (passNumber: string): Promise<LoungeAccessPass> => {
    const response = await apiClient.post<ApiResponse<LoungeAccessPass>>(
      `/retail/lounges/checkin?passNumber=${encodeURIComponent(passNumber)}`
    );
    return response.data.data;
  },
};
