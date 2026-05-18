import type { MarketType } from './common';

export interface CityDto {
  id: number;
  name: string;
  region?: string | null;
  countryCode: string;
}

export interface MarketResponse {
  id: number;
  name: string;
  city: CityDto;
  address?: string | null;
  lat?: number | null;
  lng?: number | null;
  marketType: MarketType;
  schedule: Record<string, string>;
  isActive: boolean;
  priceCount: number;
  createdAt: string;
}

export interface MarketRequest {
  name: string;
  cityId: number;
  address?: string;
  lat?: number;
  lng?: number;
  marketType?: MarketType;
  schedule?: Record<string, string>;
  isActive?: boolean;
}

export interface MarketFilters {
  cityId?: number;
  type?: MarketType;
  active?: boolean;
  page?: number;
  size?: number;
  sort?: string;
}
