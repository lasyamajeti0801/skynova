export function computeContingencyFuelKg(tripFuelKg: number, ratio = 0.05): number {
  return Math.ceil(Math.max(0, tripFuelKg) * ratio);
}

export function computeTotalBlockFuelKg(tripFuelKg: number, alternateFuelKg: number, reserveFuelKg: number): number {
  return tripFuelKg + computeContingencyFuelKg(tripFuelKg) + alternateFuelKg + reserveFuelKg;
}
