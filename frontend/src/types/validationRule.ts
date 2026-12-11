export interface ValidationRuleRequest {
  productId?: number | null;
  ruleType: string;
  thresholdPct: number;
  minPrice?: number | null;
  maxPrice?: number | null;
  description?: string | null;
  isActive?: boolean;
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

export const VALIDATION_RULE_TYPES = [
  'MEDIAN_DEVIATION',
  'GLOBAL_PRICE_RANGE',
  'MIN_MAX',
] as const;
