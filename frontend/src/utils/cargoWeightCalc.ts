import { SpecialHandlingCode } from '../types/cargo';

export function computeVolumetricWeightKg(lengthCm: number, widthCm: number, heightCm: number): number {
  return Number(((lengthCm * widthCm * heightCm) / 6000).toFixed(2));
}

export function requiresSpecialHandlingBriefing(code: SpecialHandlingCode): boolean {
  return code === 'DGR' || code === 'AVI' || code === 'VAL' || code === 'PIL';
}
