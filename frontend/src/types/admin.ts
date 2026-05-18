import type { UserRole } from './common';

export interface UserResponse {
  id: number;
  email: string;
  fullName: string;
  phone?: string | null;
  role: UserRole;
  isActive: boolean;
  lastLogin?: string | null;
  createdAt: string;
}

export interface UserRequest {
  email: string;
  fullName: string;
  phone?: string;
  role: UserRole;
  isActive: boolean;
}

export interface AuditLogResponse {
  id: number;
  createdAt: string;
  userId?: number | null;
  userEmail?: string | null;
  userFullName?: string | null;
  action: string;
  entityType?: string | null;
  entityId?: number | null;
  ipAddress?: string | null;
}

export interface ExportFilters {
  dateFrom?: string;
  dateTo?: string;
  productId?: number;
  marketId?: number;
  cityId?: number;
  status?: string;
}

export interface ExportHistoryEntry {
  id: string;
  format: 'csv' | 'pdf';
  filename: string;
  at: string;
}
