export type LoyaltyTier = 'BRONZE' | 'SILVER' | 'GOLD' | 'PLATINUM' | 'DIAMOND';

export type TransactionType =
  | 'FLIGHT_EARN'
  | 'TIER_BONUS'
  | 'AWARD_REDEMPTION'
  | 'PURCHASED_POINTS'
  | 'EXPIRATION'
  | 'TRANSFER_IN'
  | 'TRANSFER_OUT';

export type RewardType =
  | 'AWARD_FLIGHT_DISCOUNT'
  | 'CABIN_UPGRADE_BUSINESS'
  | 'CABIN_UPGRADE_FIRST'
  | 'LOUNGE_ACCESS_PASS'
  | 'EXCESS_BAGGAGE_20KG';

export type RedemptionStatus = 'ISSUED' | 'REDEEMED' | 'CANCELLED' | 'EXPIRED';

export interface LoyaltyAccount {
  id: number;
  userId?: number;
  accountNumber: string;
  tier: LoyaltyTier;
  tierDisplayName: string;
  pointsBalance: number;
  lifetimePoints: number;
  tierQualifyingPoints: number;
  tierQualifyingSectors: number;
  tierBonusMultiplier: number;
  loungeAccess: boolean;
  priorityCheckin: boolean;
  priorityBoarding: boolean;
  extraBaggageKg: number;
  freeSeatSelection: boolean;
  tierStartDate: string;
  tierExpiryDate: string;
}

export interface MileageTransaction {
  id: number;
  loyaltyAccountId: number;
  accountNumber: string;
  bookingId?: number;
  flightId?: number;
  transactionType: TransactionType;
  points: number;
  description: string;
  transactionDate: string;
}

export interface AwardRedemption {
  id: number;
  redemptionCode: string;
  loyaltyAccountId: number;
  accountNumber: string;
  rewardType: RewardType;
  rewardDisplayName: string;
  pointsSpent: number;
  status: RedemptionStatus;
  expiryDate: string;
  usedAt?: string;
  createdAt: string;
}

export interface RedeemAwardRequest {
  rewardType: RewardType;
}

export interface TransferPointsRequest {
  recipientAccountNumber: string;
  points: number;
}
