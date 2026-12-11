import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { useAuthStore } from '@/store/authStore';
import type { AuthResponse, LoginRequest, SignupRequest, UserSummaryDto } from '@/types/auth';
import type { ApiResponse } from '@/types/common';

export function useLogin() {
  const login = useAuthStore((s) => s.login);
  return useMutation({
    mutationFn: (credentials: LoginRequest) => login(credentials),
  });
}

export function useSignup() {
  return useMutation({
    mutationFn: (body: SignupRequest) =>
      unwrapApi(apiClient.post<ApiResponse<UserSummaryDto>>('/api/v1/auth/signup', body)),
  });
}

export function useLogout() {
  const logout = useAuthStore((s) => s.logout);
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: () => logout(),
    onSuccess: () => queryClient.clear(),
  });
}

export function useRefreshToken() {
  const refreshSession = useAuthStore((s) => s.refreshSession);
  return useMutation({
    mutationFn: () => refreshSession(),
  });
}

export function useCurrentUser(enabled = true) {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  return useQuery({
    queryKey: ['auth', 'me'],
    queryFn: () =>
      unwrapApi(apiClient.get<ApiResponse<UserSummaryDto>>('/api/v1/auth/me')),
    enabled: enabled && isAuthenticated,
  });
}

export async function refreshTokenRequest(refreshToken: string): Promise<AuthResponse> {
  return unwrapApi(
    apiClient.post<ApiResponse<AuthResponse>>('/api/v1/auth/refresh', { refreshToken }),
  );
}
