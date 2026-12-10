import apiClient from './client';
import {
  ApiResponse,
  PriceBreakdown,
  ApplyCouponResponse,
  Payment,
  Invoice,
  Refund,
} from '../types';

export interface ProcessPaymentPayload {
  bookingId: number;
  paymentMethod: string;
  idempotencyKey: string;
  couponCode?: string;
  billingAddress?: string;
  taxId?: string;
  cardNumber?: string;
  cardExpiry?: string;
  cardCvv?: string;
  cardholderName?: string;
}

export const paymentApi = {
  calculateFare: async (
    flightId: number,
    cabinClass: string,
    passengers: number,
    seatIds?: number[],
    couponCode?: string
  ): Promise<PriceBreakdown> => {
    let url = `/fares/calculate?flightId=${flightId}&cabinClass=${cabinClass}&passengers=${passengers}`;
    if (seatIds && seatIds.length > 0) {
      url += `&seatIds=${seatIds.join(',')}`;
    }
    if (couponCode) {
      url += `&couponCode=${encodeURIComponent(couponCode)}`;
    }
    const response = await apiClient.get<ApiResponse<PriceBreakdown>>(url);
    return response.data.data;
  },

  validateCoupon: async (code: string, bookingAmount: number): Promise<ApplyCouponResponse> => {
    const response = await apiClient.post<ApiResponse<ApplyCouponResponse>>('/coupons/validate', {
      code,
      bookingAmount,
    });
    return response.data.data;
  },

  processPayment: async (payload: ProcessPaymentPayload): Promise<Payment> => {
    const response = await apiClient.post<ApiResponse<Payment>>('/payments/process', payload);
    return response.data.data;
  },

  getPaymentByReference: async (paymentReference: string): Promise<Payment> => {
    const response = await apiClient.get<ApiResponse<Payment>>(`/payments/${paymentReference}`);
    return response.data.data;
  },

  getPaymentByBooking: async (bookingId: number): Promise<Payment> => {
    const response = await apiClient.get<ApiResponse<Payment>>(`/payments/booking/${bookingId}`);
    return response.data.data;
  },

  getInvoiceByNumber: async (invoiceNumber: string): Promise<Invoice> => {
    const response = await apiClient.get<ApiResponse<Invoice>>(`/invoices/${invoiceNumber}`);
    return response.data.data;
  },

  getInvoiceByBooking: async (bookingId: number): Promise<Invoice> => {
    const response = await apiClient.get<ApiResponse<Invoice>>(`/invoices/booking/${bookingId}`);
    return response.data.data;
  },

  getRefundQuote: async (bookingId: number): Promise<Refund> => {
    const response = await apiClient.get<ApiResponse<Refund>>(`/refunds/quote/${bookingId}`);
    return response.data.data;
  },

  processRefund: async (bookingId: number, reason: string): Promise<Refund> => {
    const response = await apiClient.post<ApiResponse<Refund>>('/refunds/process', {
      bookingId,
      reason,
    });
    return response.data.data;
  },
};
