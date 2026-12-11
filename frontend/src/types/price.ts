import type { EntryStatus, PriceTrend } from './common';

export type EntrySource = 'COLLECTOR' | 'COMMUNITY';
import type { UserSummaryDto } from './auth';
import type { ProductResponse } from './product';
import type { MarketResponse } from './market';

export interface ProductRefDto {
  id: number;
  name: string;
  namePt?: string | null;
  category?: string | null;
  categoryPt?: string | null;
  defaultUnit?: string | null;
}

export interface MarketRefDto {
  id: number;
  name: string;
  marketType?: string | null;
  cityName?: string | null;
}

export interface CityRefDto {
  id: number;
  name: string;
}

export interface MarketPriceDto {
  marketId: number;
  marketName: string;
  marketType: string;
  cityName: string;
  minPrice: number;
  maxPrice: number;
  avgPrice: number;
  unit: string;
  entryCount: number;
  confidenceScore: number;
  priceDate: string;
  lat?: number | null;
  lng?: number | null;
  distanceKm?: number | null;
}

export interface PriceHistoryPointDto {
  date: string;
  avgPrice: number;
  minPrice: number;
  maxPrice: number;
  entryCount: number;
}

export interface PriceHistoryResponse {
  product: ProductRefDto;
  market: MarketRefDto;
  points: PriceHistoryPointDto[];
  trend: PriceTrend;
  variationPct: number;
  avgPrice: number;
  minPrice: number;
  maxPrice: number;
  periodDays: number;
}

export interface PriceComparisonResponse {
  product: ProductRefDto;
  city: CityRefDto | null;
  priceDate: string;
  markets: MarketPriceDto[];
  cheapestMarket: MarketPriceDto | null;
  mostExpensive: MarketPriceDto | null;
  savingsAmount: number;
  savingsPct: number;
}

export interface PriceSummaryDto {
  productId: number;
  productName: string;
  marketId: number;
  marketName: string;
  minPrice: number;
  maxPrice: number;
  avgPrice: number;
  unit: string;
  priceDate: string;
  entryCount: number;
  confidenceScore: number;
  lastUpdated: string;
}

export interface MarketSheetProductDto {
  product: ProductRefDto;
  minPrice: number;
  maxPrice: number;
  avgPrice: number;
  unit: string;
  entryCount: number;
  confidenceScore: number;
}

export interface MarketPriceSheetResponse {
  market: MarketRefDto;
  priceDate: string;
  products: MarketSheetProductDto[];
}

export interface BasketItemRequest {
  productId: number;
  quantity: number;
  unit: string;
}

export interface BasketCompareRequest {
  cityId: number;
  items: BasketItemRequest[];
}

export interface BasketItemPriceDto {
  productId: number;
  productName: string;
  quantity: number;
  unit: string;
  unitPrice: number | null;
  lineTotal: number | null;
  available: boolean;
}

export interface MarketBasketDto {
  market: MarketRefDto;
  totalCost: number;
  items: BasketItemPriceDto[];
  missingCount: number;
}

export interface BasketComparisonResponse {
  cityId: number;
  priceDate: string;
  markets: MarketBasketDto[];
  missingProducts: ProductRefDto[];
}

export interface PriceEntryRequest {
  productId: number;
  marketId: number;
  price: number;
  unit: string;
  priceDate: string;
  comment?: string;
  photoUrl?: string;
}

export interface ValidationResponse {
  id: number;
  validator: UserSummaryDto;
  action: string;
  note?: string | null;
  originalPrice?: number | null;
  correctedPrice?: number | null;
  validatedAt: string;
}

export interface PriceEntryResponse {
  id: number;
  product: ProductResponse;
  market: MarketResponse;
  collector: UserSummaryDto;
  price: number;
  unit: string;
  priceDate: string;
  status: EntryStatus;
  source: EntrySource;
  confidenceScore: number;
  comment?: string | null;
  photoUrl?: string | null;
  validations: ValidationResponse[];
  createdAt: string;
}

export interface ValidationRequest {
  action: string;
  note?: string;
  correctedPrice?: number;
}

export interface ValidationRuleResponse {
  id: number;
  productId?: number | null;
  productName?: string | null;
  ruleType: string;
  thresholdPct: number;
  minPrice?: number | null;
  maxPrice?: number | null;
  description?: string | null;
  isActive: boolean;
  createdAt: string;
}

export interface CollectorAssignmentResponse {
  id: number;
  market: MarketResponse;
  startDate: string;
  endDate?: string | null;
  active: boolean;
}
