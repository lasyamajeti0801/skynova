import apiClient from './client';
import {
  ApiResponse,
  LoyaltyAccount,
  MileageTransaction,
  AwardRedemption,
  RedeemAwardRequest,
  TransferPointsRequest,
} from '../types';

export const loyaltyApi = {
  getMyAccount: async (): Promise<LoyaltyAccount> => {
    const response = await apiClient.get<ApiResponse<LoyaltyAccount>>('/loyalty/my');
    return response.data.data;
  },

  getAccountByNumber: async (accountNumber: string): Promise<LoyaltyAccount> => {
    const response = await apiClient.get<ApiResponse<LoyaltyAccount>>(
      `/loyalty/account/${accountNumber}`
    );
    return response.data.data;
  },

  redeemAward: async (payload: RedeemAwardRequest): Promise<AwardRedemption> => {
    const response = await apiClient.post<ApiResponse<AwardRedemption>>(
      '/loyalty/redeem',
      payload
    );
    return response.data.data;
  },

  transferPoints: async (payload: TransferPointsRequest): Promise<void> => {
    await apiClient.post('/loyalty/transfer', payload);
  },

  getTransactions: async (): Promise<MileageTransaction[]> => {
    const response = await apiClient.get<ApiResponse<MileageTransaction[]>>(
      '/loyalty/transactions'
    );
    return response.data.data;
  },

  getRedemptions: async (): Promise<AwardRedemption[]> => {
    const response = await apiClient.get<ApiResponse<AwardRedemption[]>>(
      '/loyalty/redemptions'
    );
    return response.data.data;
  },
};
