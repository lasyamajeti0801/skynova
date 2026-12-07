import { CharterQuoteStatus } from '../types/charter';

export function estimateCharterFlightHours(distanceNm: number, cruiseSpeedKts = 460): number {
  return Number((Math.max(0, distanceNm) / cruiseSpeedKts).toFixed(2));
}

export function canAcceptCharterQuote(status: CharterQuoteStatus): boolean {
  return status === 'PROPOSED';
}
