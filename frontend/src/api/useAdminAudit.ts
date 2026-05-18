import { useQuery } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { AuditLogResponse } from '@/types/admin';
import type { ApiResponse, PageResponse } from '@/types/common';

export function useAdminAuditLogs(
  action?: string,
  userId?: number,
  from?: string,
  to?: string,
  page = 0,
  size = 20,
) {
  return useQuery({
    queryKey: ['admin', 'audit', { action, userId, from, to, page, size }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<AuditLogResponse>>>('/api/v1/admin/audit-logs', {
          params: { action, userId, from, to, page, size },
        }),
      ),
  });
}
