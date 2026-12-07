import { PriceBreakdown } from '../types/payment';

export function computeTaxesAndFees(breakdown: PriceBreakdown): number {
  return breakdown.fuelSurcharge + breakdown.airportTax + breakdown.vatAmount;
}

export function hasDiscountApplied(breakdown: PriceBreakdown): boolean {
  return breakdown.discountAmount > 0;
}
