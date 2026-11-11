export type StoreCategory =
  | 'DUTY_FREE'
  | 'LUXURY_FASHION'
  | 'ELECTRONICS'
  | 'FINE_DINING'
  | 'CAFE_BAKERY'
  | 'PHARMACY';

export type ProductCategory =
  | 'PERFUMES_COSMETICS'
  | 'LIQUOR_TOBACCO'
  | 'WATCHES_JEWELRY'
  | 'CONFECTIONERY'
  | 'TECH_TRAVEL';

export type PickupType = 'STORE_PICKUP' | 'GATE_DELIVERY' | 'SEAT_DELIVERY';

export type DutyFreeOrderStatus =
  | 'ORDERED'
  | 'PREPARED'
  | 'DELIVERED'
  | 'COLLECTED'
  | 'CANCELLED';

export type LoungeTierAccess = 'ALL_PREMIUM' | 'GOLD_ABOVE' | 'FIRST_CLASS_ONLY';

export interface ConcessionStore {
  id: number;
  airportId: number;
  airportIata: string;
  storeName: string;
  storeCategory: StoreCategory;
  terminal: string;
  locationGateRef: string;
  openingHours: string;
  isActive: boolean;
}

export interface DutyFreeProduct {
  id: number;
  storeId: number;
  storeName: string;
  sku: string;
  productName: string;
  brand: string;
  category: ProductCategory;
  categoryDescription: string;
  retailPrice: number;
  dutyFreePrice: number;
  savingsPercent: number;
  currency: string;
  stockQuantity: number;
  allowGateDelivery: boolean;
  isActive: boolean;
}

export interface DutyFreeOrder {
  id: number;
  orderReference: string;
  bookingId: number;
  pnr: string;
  productId: number;
  productName: string;
  brand: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  pickupType: PickupType;
  orderStatus: DutyFreeOrderStatus;
  createdAt: string;
}

export interface AirportLounge {
  id: number;
  airportId: number;
  airportIata: string;
  loungeName: string;
  terminal: string;
  tierAccessLevel: LoungeTierAccess;
  tierAccessLevelDescription: string;
  capacity: number;
  walkinDayPassPrice: number;
  hasShowers: boolean;
  hasNapPods: boolean;
  hasPrivateSuites: boolean;
  isOpen24h: boolean;
}

export interface LoungeAccessPass {
  id: number;
  passNumber: string;
  loungeId: number;
  loungeName: string;
  terminal: string;
  bookingId?: number;
  passengerName: string;
  passType: string;
  validDate: string;
  isCheckedIn: boolean;
  checkedInAt?: string;
}

export interface CreateDutyFreeOrderRequest {
  bookingId: number;
  productId: number;
  quantity: number;
  pickupType?: PickupType;
}

export interface PurchaseLoungePassRequest {
  loungeId: number;
  bookingId?: number;
  passengerName: string;
  validDate?: string;
}
