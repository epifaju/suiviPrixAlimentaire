import { beforeEach, describe, expect, it, vi } from 'vitest';

vi.mock('@/lib/apiClient', () => ({
  apiClient: {
    post: vi.fn(),
  },
  unwrapApi: async (p: Promise<{ data: { success: boolean; data: unknown } }>) => {
    const { data } = await p;
    return data.data;
  },
}));

import { apiClient } from '@/lib/apiClient';
import { useAuthStore } from '@/store/authStore';

describe('authStore', () => {
  beforeEach(() => {
    useAuthStore.setState({
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,
    });
    vi.clearAllMocks();
  });

  it('setTokens authentifie l utilisateur', () => {
    useAuthStore.getState().setTokens('access', 'refresh', {
      id: 1,
      email: 'u@test.local',
      fullName: 'User',
      role: 'USER',
    });
    const state = useAuthStore.getState();
    expect(state.isAuthenticated).toBe(true);
    expect(state.accessToken).toBe('access');
  });

  it('login appelle l API et stocke les tokens', async () => {
    vi.mocked(apiClient.post).mockResolvedValue({
      data: {
        success: true,
        data: {
          accessToken: 'a',
          refreshToken: 'r',
          user: { id: 1, email: 'a@t.local', fullName: 'A', role: 'ADMIN' },
        },
      },
    });

    await useAuthStore.getState().login({ email: 'a@t.local', password: 'Password123!' });
    expect(useAuthStore.getState().isAuthenticated).toBe(true);
  });

  it('logout réinitialise la session', async () => {
    useAuthStore.getState().setTokens('a', 'r', {
      id: 1,
      email: 'a@t.local',
      fullName: 'A',
      role: 'USER',
    });
    vi.mocked(apiClient.post).mockResolvedValue({ data: { success: true } });
    await useAuthStore.getState().logout();
    expect(useAuthStore.getState().isAuthenticated).toBe(false);
  });
});
