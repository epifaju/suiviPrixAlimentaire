import type { ProductRefDto, MarketRefDto } from '@/types/price';

export type ShortageStatus = 'REPORTED' | 'CONFIRMED' | 'DISMISSED';

export interface StockShortageRequest {
  productId: number;
  marketId: number;
  comment?: string;
}

export interface StockShortageResponse {
  id: number;
  productId: number;
  productName: string;
  marketId: number;
  marketName: string;
  cityName: string;
  status: ShortageStatus;
  comment?: string;
  reportedAt: string;
}

export interface ForecastPointDto {
  date: string;
  price: number;
  forecast: boolean;
}

export interface PriceForecastResponse {
  product: ProductRefDto;
  market: MarketRefDto;
  horizonDays: number;
  currentAvgPrice: number;
  forecastPrice: number;
  variationPct: number;
  method: string;
  points: ForecastPointDto[];
}

export interface PriceHeatmapCellDto {
  productId: number;
  productName: string;
  namePt?: string | null;
  marketId: number;
  marketName: string;
  avgPrice: number;
  intensity: number;
}

export interface PriceHeatmapResponse {
  cityId?: number | null;
  cells: PriceHeatmapCellDto[];
}

export interface PublicVolatilityProduct {
  productId: number;
  productName: string;
  category: string;
  volatilityPct: number;
  minPrice: number;
  maxPrice: number;
  avgPrice: number;
}

export interface PublicInsightsResponse {
  entriesToday: number;
  weeklyApprovalRate: number;
  topVolatileProducts: PublicVolatilityProduct[];
  activeShortages: StockShortageResponse[];
  disclaimer: string;
}
