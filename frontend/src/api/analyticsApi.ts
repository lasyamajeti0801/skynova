import apiClient from './client';
import { ApiResponse, ExecutiveKpiSummary, RouteAnalytics } from '../types';

export const analyticsApi = {
  getExecutiveKpiSummary: async (): Promise<ExecutiveKpiSummary> => {
    const response = await apiClient.get<ApiResponse<ExecutiveKpiSummary>>('/analytics/kpis');
    return response.data.data;
  },

  getRouteAnalytics: async (): Promise<RouteAnalytics[]> => {
    const response = await apiClient.get<ApiResponse<RouteAnalytics[]>>('/analytics/routes');
    return response.data.data;
  },
};
