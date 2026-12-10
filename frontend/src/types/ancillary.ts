export type AncillaryCategory =
  | 'DINING_PREORDER'
  | 'SATELLITE_WIFI'
  | 'SEAT_ADDON'
  | 'AIRPORT_VIP'
  | 'CARBON_OFFSET';

export type DietaryType =
  | 'VEGAN'
  | 'KOSHER'
  | 'HALAL'
  | 'GLUTEN_FREE'
  | 'CHILDREN'
  | 'CHEF_SIGNATURE';

export type AncillaryOrderStatus =
  | 'CONFIRMED'
  | 'FULFILLED'
  | 'REFUNDED'
  | 'CANCELLED';

export interface AncillaryItem {
  id: number;
  serviceCode: string;
  category: AncillaryCategory;
  categoryDisplayName: string;
  title: string;
  description: string;
  price: number;
  currency: string;
  availableCabinClasses?: string;
  isActive: boolean;
}

export interface BookingAncillaryOrder {
  id: number;
  bookingId: number;
  ancillaryItemId: number;
  serviceCode: string;
  title: string;
  category: AncillaryCategory;
  passengerId?: number;
  passengerName?: string;
  flightId?: number;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  status: AncillaryOrderStatus;
  specialInstructions?: string;
  createdAt: string;
}

export interface InflightMealOption {
  id: number;
  ancillaryItemId?: number;
  mealCode: string;
  name: string;
  dietaryType: DietaryType;
  calories?: number;
  allergens?: string;
  isHalalCertified: boolean;
  isKosherCertified: boolean;
}

export interface WifiAccessPass {
  id: number;
  accessVoucherCode: string;
  bookingId: number;
  flightId: number;
  flightNumber: string;
  planName: string;
  deviceLimit: number;
  bandwidthMbps: number;
  isUnlimitedStreaming: boolean;
  status: string;
  createdAt: string;
}

export interface CarbonOffsetContribution {
  id: number;
  bookingId: number;
  flightId: number;
  flightNumber: string;
  co2KgOffset: number;
  contributionAmount: number;
  safInvestmentShare: number;
  certificateNumber: string;
  createdAt: string;
}

export interface AddAncillaryOrderRequest {
  bookingId: number;
  ancillaryItemId: number;
  passengerId?: number;
  flightId?: number;
  quantity: number;
  specialInstructions?: string;
}
