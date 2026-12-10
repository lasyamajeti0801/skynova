import { TurnaroundMilestoneStatus } from '../types/ramp';

export function isMilestoneComplete(status: TurnaroundMilestoneStatus): boolean {
  return status === 'COMPLETED';
}

export function isTurnaroundAtRisk(status: TurnaroundMilestoneStatus): boolean {
  return status === 'DELAYED';
}
