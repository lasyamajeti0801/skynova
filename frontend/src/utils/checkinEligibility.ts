import { CheckInRequest, CheckInStatus } from '../types/checkin';

export function canBoardFlight(status: CheckInStatus): boolean {
  return status === 'CHECKED_IN';
}

export function isValidCheckInPayload(req: CheckInRequest): boolean {
  return req.pnr.trim().length === 6 && req.baggageCount >= 0 && req.baggageWeightKg >= 0;
}
