export function formatFlightLevel(feet: number): string {
  const fl = Math.round(feet / 100);
  return `FL${String(fl).padStart(3, '0')}`;
}

export function formatKnots(knots: number): string {
  return `${Math.round(knots)} kt`;
}
