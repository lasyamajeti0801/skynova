import { TaxiClearanceStatus } from '../types/guidance';

export function isActiveTaxiClearance(status: TaxiClearanceStatus): boolean {
  return status === 'ISSUED' || status === 'ACTIVE' || status === 'HOLD_SHORT';
}
