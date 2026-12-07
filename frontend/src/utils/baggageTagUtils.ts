export const STANDARD_CHECKED_BAG_LIMIT_KG = 23;

export function isOverweightBag(weightKg: number, limitKg = STANDARD_CHECKED_BAG_LIMIT_KG): boolean {
  return weightKg > limitKg;
}

export function calculateExcessKg(weightKg: number, limitKg = STANDARD_CHECKED_BAG_LIMIT_KG): number {
  return Math.max(0, Number((weightKg - limitKg).toFixed(2)));
}
