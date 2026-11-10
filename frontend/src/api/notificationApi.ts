import apiClient from './client';
import { ApiResponse, NotificationItem, SendFlightAlertRequest } from '../types';

export const notificationApi = {
  getMyNotifications: async (unreadOnly = false): Promise<NotificationItem[]> => {
    const response = await apiClient.get<ApiResponse<NotificationItem[]>>(
      `/notifications/my?unreadOnly=${unreadOnly}`
    );
    return response.data.data;
  },

  getUnreadCount: async (): Promise<number> => {
    const response = await apiClient.get<ApiResponse<{ unreadCount: number }>>(
      '/notifications/unread-count'
    );
    return response.data.data.unreadCount;
  },

  markAsRead: async (id: number): Promise<void> => {
    await apiClient.put(`/notifications/${id}/read`);
  },

  markAllAsRead: async (): Promise<void> => {
    await apiClient.put('/notifications/mark-all-read');
  },

  broadcastFlightAlert: async (payload: SendFlightAlertRequest): Promise<{ passengersNotified: number }> => {
    const response = await apiClient.post<ApiResponse<{ passengersNotified: number }>>(
      '/notifications/flight-alert',
      payload
    );
    return response.data.data;
  },
};
