import { CorsiaComplianceStatus } from '../types/sustainability';

export function estimateSafCo2ReductionPercent(safBlendRatioPercent: number): number {
  const clamped = Math.min(100, Math.max(0, safBlendRatioPercent));
  return Number((clamped * 0.8).toFixed(2));
}

export function needsCorsiaOffset(status: CorsiaComplianceStatus): boolean {
  return status !== 'COMPLIANT';
}
