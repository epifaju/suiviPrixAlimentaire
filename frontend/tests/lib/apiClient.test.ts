import { describe, expect, it, vi } from 'vitest';
import type { AxiosResponse } from 'axios';
import { unwrapApi } from '@/lib/apiClient';
import type { ApiResponse } from '@/types/common';

describe('unwrapApi', () => {
  it('retourne data quand success', async () => {
    const response = {
      data: { success: true, data: { id: 1 }, message: null },
    } as AxiosResponse<ApiResponse<{ id: number }>>;

    await expect(unwrapApi(Promise.resolve(response))).resolves.toEqual({ id: 1 });
  });

  it('lève une erreur quand success est false', async () => {
    const response = {
      data: { success: false, data: null, message: 'Erreur API' },
    } as AxiosResponse<ApiResponse<null>>;

    await expect(unwrapApi(Promise.resolve(response))).rejects.toThrow('Erreur API');
  });
});
