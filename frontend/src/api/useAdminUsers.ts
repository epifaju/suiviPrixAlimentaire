import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse, PageResponse } from '@/types/common';
import type { UserRequest, UserResponse } from '@/types/admin';

export function useAdminUsers(
  role?: string,
  active?: boolean,
  search?: string,
  page = 0,
  size = 20,
  sort = 'createdAt,desc',
) {
  return useQuery({
    queryKey: ['admin', 'users', { role, active, search, page, size, sort }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<UserResponse>>>('/api/v1/admin/users', {
          params: { role, active, search, page, size, sort },
        }),
      ),
  });
}

export function useCreateUser() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: UserRequest) =>
      unwrapApi(apiClient.post<ApiResponse<UserResponse>>('/api/v1/admin/users', body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['admin', 'users'] }),
  });
}

export function useUpdateUser() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: UserRequest }) =>
      unwrapApi(apiClient.put<ApiResponse<UserResponse>>(`/api/v1/admin/users/${id}`, body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['admin', 'users'] }),
  });
}

export function useDeactivateUser() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) =>
      unwrapApi(apiClient.delete<ApiResponse<void>>(`/api/v1/admin/users/${id}`)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['admin', 'users'] }),
  });
}

export function useResetUserPassword() {
  return useMutation({
    mutationFn: async (id: number) => {
      const { data } = await apiClient.post<ApiResponse<void>>(
        `/api/v1/admin/users/${id}/reset-password`,
      );
      return data.message ?? '';
    },
  });
}
