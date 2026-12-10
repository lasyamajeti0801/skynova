export type PaymentMethod = 'CREDIT_CARD' | 'DEBIT_CARD' | 'NET_BANKING' | 'DIGITAL_WALLET';

export type PaymentStatus = 'PENDING' | 'COMPLETED' | 'FAILED' | 'REFUNDED';

export type InvoiceStatus = 'ISSUED' | 'PAID' | 'VOIDED' | 'REFUNDED';

export type RefundStatus = 'REQUESTED' | 'PROCESSED' | 'FAILED';

export interface PriceBreakdown {
  baseFare: number;
  seatSurcharges: number;
  fuelSurcharge: number;
  airportTax: number;
  vatAmount: number;
  discountAmount: number;
  grandTotal: number;
  currency: string;
}

export interface ApplyCouponResponse {
  valid: boolean;
  code: string;
  discountAmount: number;
  revisedTotalAmount: number;
  message: string;
}

export interface Payment {
  id: number;
  bookingId: number;
  pnr: string;
  paymentReference: string;
  paymentMethod: PaymentMethod;
  paymentStatus: PaymentStatus;
  amount: number;
  currency: string;
  transactionId?: string;
  paidAt?: string;
  invoiceNumber?: string;
}

export interface Invoice {
  id: number;
  invoiceNumber: string;
  bookingId: number;
  pnr: string;
  customerName: string;
  customerEmail: string;
  billingAddress?: string;
  taxId?: string;
  baseAmount: number;
  fuelSurcharge: number;
  airportTax: number;
  vatAmount: number;
  discountAmount: number;
  totalAmount: number;
  invoiceStatus: InvoiceStatus;
  issuedAt: string;
}

export interface Refund {
  id: number;
  bookingId: number;
  pnr: string;
  refundReference: string;
  originalAmount: number;
  cancellationPenalty: number;
  refundAmount: number;
  refundStatus: RefundStatus;
  reason: string;
  processedAt?: string;
}
