export type NotificationType =
  | 'FLIGHT_DELAY'
  | 'GATE_CHANGE'
  | 'BOARDING_CALL'
  | 'BAGGAGE_UPDATE'
  | 'BOOKING_CONFIRMATION'
  | 'PAYMENT_SUCCESS'
  | 'SECURITY_ALERT';

export type NotificationChannel = 'IN_APP' | 'EMAIL' | 'SMS' | 'PUSH';

export type NotificationPriority = 'LOW' | 'NORMAL' | 'HIGH' | 'URGENT';

export interface NotificationItem {
  id: number;
  userId?: number;
  bookingId?: number;
  pnr?: string;
  flightId?: number;
  flightNumber?: string;
  type: NotificationType;
  channel: NotificationChannel;
  priority: NotificationPriority;
  title: string;
  message: string;
  read: boolean;
  readAt?: string;
  sentAt: string;
}

export interface SendFlightAlertRequest {
  flightId: number;
  type: NotificationType;
  channel?: NotificationChannel;
  priority?: NotificationPriority;
  title: string;
  message: string;
}
