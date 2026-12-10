import { BaggageTrackingScanEvent } from '../types/brs';

export function isBagReadyForAircraftLoad(events: BaggageTrackingScanEvent[]): boolean {
  return events.some((ev) => ev.isSecurityCleared);
}
