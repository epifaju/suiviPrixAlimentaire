import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { AuthResponse, LoginRequest, UserSummaryDto } from '@/types/auth';
import { apiClient, unwrapApi } from '@/lib/apiClient';

interface AuthState {
  user: UserSummaryDto | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  login: (credentials: LoginRequest) => Promise<void>;
  logout: () => Promise<void>;
  refreshSession: () => Promise<void>;
  setUser: (user: UserSummaryDto) => void;
  setTokens: (accessToken: string, refreshToken: string, user: UserSummaryDto) => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,

      setUser: (user) => set({ user }),

      setTokens: (accessToken, refreshToken, user) =>
        set({ accessToken, refreshToken, user, isAuthenticated: true }),

      login: async (credentials) => {
        const data = await unwrapApi(
          apiClient.post<{ success: boolean; data: AuthResponse }>('/api/v1/auth/login', credentials),
        );
        set({
          user: data.user,
          accessToken: data.accessToken,
          refreshToken: data.refreshToken,
          isAuthenticated: true,
        });
      },

      logout: async () => {
        const refreshToken = get().refreshToken;
        try {
          if (refreshToken) {
            await apiClient.post('/api/v1/auth/logout', { refreshToken });
          }
        } catch {
          /* ignore */
        }
        set({
          user: null,
          accessToken: null,
          refreshToken: null,
          isAuthenticated: false,
        });
      },

      refreshSession: async () => {
        const refreshToken = get().refreshToken;
        if (!refreshToken) return;
        const data = await unwrapApi(
          apiClient.post<{ success: boolean; data: AuthResponse }>('/api/v1/auth/refresh', {
            refreshToken,
          }),
        );
        set({
          user: data.user,
          accessToken: data.accessToken,
          refreshToken: data.refreshToken,
          isAuthenticated: true,
        });
      },
    }),
    {
      name: 'foodprice-auth',
      partialize: (state) => ({
        user: state.user,
        accessToken: state.accessToken,
        refreshToken: state.refreshToken,
        isAuthenticated: state.isAuthenticated,
      }),
    },
  ),
);
