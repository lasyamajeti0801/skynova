import React, { createContext, useContext, useState, useEffect } from 'react';
import { AuthResponse, LoginPayload, RegisterPayload, RoleType, UserProfile } from '../types';
import { authApi } from '../api/authApi';

interface AuthContextType {
  user: UserProfile | null;
  roles: RoleType[];
  token: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  isAdmin: boolean;
  isOps: boolean;
  login: (payload: LoginPayload) => Promise<void>;
  register: (payload: RegisterPayload) => Promise<void>;
  logout: () => Promise<void>;
  refreshProfile: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserProfile | null>(null);
  const [token, setToken] = useState<string | null>(localStorage.getItem('arams_access_token'));
  const [roles, setRoles] = useState<RoleType[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  const saveAuthSession = (authData: AuthResponse) => {
    localStorage.setItem('arams_access_token', authData.accessToken);
    localStorage.setItem('arams_refresh_token', authData.refreshToken);
    setToken(authData.accessToken);
    setRoles(authData.roles);
  };

  const clearAuthSession = () => {
    localStorage.removeItem('arams_access_token');
    localStorage.removeItem('arams_refresh_token');
    setToken(null);
    setUser(null);
    setRoles([]);
  };

  const refreshProfile = async () => {
    try {
      const profile = await authApi.getProfile();
      setUser(profile);
      setRoles(profile.roles);
    } catch {
      clearAuthSession();
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (token) {
      refreshProfile();
    } else {
      setIsLoading(false);
    }
  }, [token]);

  const login = async (payload: LoginPayload) => {
    const authData = await authApi.login(payload);
    saveAuthSession(authData);
    await refreshProfile();
  };

  const register = async (payload: RegisterPayload) => {
    const authData = await authApi.register(payload);
    saveAuthSession(authData);
    await refreshProfile();
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch {
      // Ignore network errors on logout
    } finally {
      clearAuthSession();
    }
  };

  const isAdmin = roles.some((r) =>
    ['ROLE_SUPER_ADMIN', 'ROLE_AIRPORT_ADMIN', 'ROLE_AIRLINE_ADMIN'].includes(r)
  );

  const isOps = roles.some((r) =>
    ['ROLE_FLIGHT_OPS_MANAGER', 'ROLE_GROUND_STAFF', 'ROLE_CHECKIN_STAFF', 'ROLE_SECURITY_STAFF'].includes(r)
  );

  return (
    <AuthContext.Provider
      value={{
        user,
        roles,
        token,
        isAuthenticated: !!token && !!user,
        isLoading,
        isAdmin,
        isOps,
        login,
        register,
        logout,
        refreshProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
