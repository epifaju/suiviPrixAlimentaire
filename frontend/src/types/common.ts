export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string | null;
  code?: string | null;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  total: number;
  totalPages: number;
}

export type Language = 'fr' | 'pt';
export type Theme = 'light' | 'dark';

export type PriceTrend = 'HAUSSE' | 'BAISSE' | 'STABLE';

export type EntryStatus = 'DRAFT' | 'PENDING' | 'APPROVED' | 'REJECTED' | 'CORRECTED';

export type MarketType = 'DAILY' | 'WEEKLY' | 'WHOLESALE' | 'SUPERMARKET' | 'OTHER';

export type UserRole =
  | 'VISITOR'
  | 'USER'
  | 'COLLECTOR'
  | 'VALIDATOR'
  | 'ANALYST'
  | 'ADMIN';

export type ThresholdType = 'ABOVE' | 'BELOW' | 'VARIATION_PCT';
