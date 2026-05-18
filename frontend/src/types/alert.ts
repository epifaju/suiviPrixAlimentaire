import type { ThresholdType } from './common';
import type { CityDto } from './market';
import type { MarketResponse } from './market';
import type { ProductResponse } from './product';

export interface AlertResponse {
  id: number;
  product: ProductResponse;
  market?: MarketResponse | null;
  city?: CityDto | null;
  thresholdType: ThresholdType;
  thresholdValue: number;
  channel: string;
  isActive: boolean;
  lastTriggered?: string | null;
  createdAt: string;
}

export interface AlertRequest {
  productId: number;
  marketId?: number;
  cityId?: number;
  thresholdType: ThresholdType;
  thresholdValue: number;
  channel?: string;
  isActive?: boolean | null;
}

export interface ActivityStatDto {
  id: number;
  name: string;
  entryCount: number;
}

export interface DashboardStatsDto {
  totalEntriesToday: number;
  pendingValidations: number;
  anomaliesCount: number;
  approvalRate: number;
  activeCollectors: number;
  topProductsByActivity: ActivityStatDto[];
  topMarketsByActivity: ActivityStatDto[];
  priceAlerts: number;
}

export interface ProductVolatilityDto {
  productId: number;
  productName: string;
  category: string;
  volatilityPct: number;
  minPrice: number;
  maxPrice: number;
  avgPrice: number;
}
