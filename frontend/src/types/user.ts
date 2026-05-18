import type { UserRole } from './common';

export interface CityResponse {
  id: number;
  name: string;
  region?: string | null;
  countryCode: string;
  isActive: boolean; // JSON field from backend CityResponse
  createdAt: string;
}

export interface CityRequest {
  name: string;
  region?: string;
  countryCode: string;
  isActive?: boolean;
}

export interface UserFilters {
  role?: UserRole;
  active?: boolean;
  page?: number;
  size?: number;
}
