// ============================================================
// Fichier : frontend/src/types/assignment.ts
// Étape : P1 – Admin assignations collecteur
// Rôle : DTOs CRUD /api/v1/admin/assignments
// ============================================================

import type { MarketResponse } from './market';

export interface AdminAssignmentResponse {
  id: number;
  collectorId: number;
  collectorName: string;
  collectorEmail: string;
  market: MarketResponse;
  startDate: string;
  endDate?: string | null;
  active: boolean;
  createdAt: string;
}

export interface AdminAssignmentCreateRequest {
  collectorId: number;
  marketId: number;
  startDate: string;
  endDate?: string;
}

export interface AdminAssignmentUpdateRequest {
  marketId?: number;
  startDate?: string;
  endDate?: string | null;
  active?: boolean;
}

export interface AdminAssignmentFilters {
  collectorId?: number;
  marketId?: number;
  active?: boolean;
  page?: number;
  size?: number;
}
