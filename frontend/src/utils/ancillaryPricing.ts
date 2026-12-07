export function calculateAncillarySubtotal(unitPrice: number, quantity: number): number {
  if (quantity <= 0 || unitPrice < 0) {
    return 0;
  }
  return Number((unitPrice * quantity).toFixed(2));
}
