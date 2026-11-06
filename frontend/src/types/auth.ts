export type RoleType =
  | 'ROLE_SUPER_ADMIN'
  | 'ROLE_AIRPORT_ADMIN'
  | 'ROLE_AIRLINE_ADMIN'
  | 'ROLE_FLIGHT_OPS_MANAGER'
  | 'ROLE_GROUND_STAFF'
  | 'ROLE_CHECKIN_STAFF'
  | 'ROLE_SECURITY_STAFF'
  | 'ROLE_FINANCE_STAFF'
  | 'ROLE_CUSTOMER'
  | 'ROLE_CUSTOMER_SUPPORT';

export interface UserProfile {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  status: 'ACTIVE' | 'INACTIVE' | 'SUSPENDED' | 'LOCKED';
  roles: RoleType[];
  lastLoginAt?: string;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  roles: RoleType[];
}

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone?: string;
}
