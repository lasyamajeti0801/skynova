export function buildBoardingQrPayload(pnr: string, flightNumber: string, seatNumber: string): string {
  return `SKYNOVA|${pnr.toUpperCase()}|${flightNumber.toUpperCase()}|${seatNumber.toUpperCase()}`;
}
