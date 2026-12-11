import type { UserRole } from './common';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
  role: UserRole;
  phone?: string;
}

/** Inscription publique — rôle forcé USER côté backend */
export interface SignupRequest {
  email: string;
  password: string;
  fullName: string;
  phone?: string;
}

export interface UserSummaryDto {
  id: number;
  email: string;
  fullName: string;
  role: UserRole;
  phone?: string | null;
  active: boolean;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserSummaryDto;
}
