import { NavigationProcedureWaypoint } from '../types/navigation';

export function formatAltitudeConstraint(wp: NavigationProcedureWaypoint): string {
  if (!wp.altitudeConstraintFeet) {
    return 'UNRESTRICTED';
  }
  return `${wp.altitudeConstraintFeet.toLocaleString('en-US')} ft`;
}
