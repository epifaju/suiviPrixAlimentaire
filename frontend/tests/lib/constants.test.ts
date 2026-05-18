import { describe, expect, it } from 'vitest';
import { FALLBACK_CITIES, ROLE_HIERARCHY, STALE_TIME_CATALOG, STALE_TIME_PRICES } from '@/lib/constants';

describe('constants', () => {
  it('expose les durées de cache', () => {
    expect(STALE_TIME_PRICES).toBe(300_000);
    expect(STALE_TIME_CATALOG).toBe(3_600_000);
  });

  it('définit la hiérarchie des rôles', () => {
    expect(ROLE_HIERARCHY).toContain('ADMIN');
    expect(ROLE_HIERARCHY.indexOf('ADMIN')).toBeGreaterThan(ROLE_HIERARCHY.indexOf('USER'));
  });

  it('fournit des villes de secours', () => {
    expect(FALLBACK_CITIES.length).toBeGreaterThanOrEqual(3);
    expect(FALLBACK_CITIES[0]?.countryCode).toBe('GNB');
    expect(FALLBACK_CITIES[0]?.name).toBe('Bissau');
  });
});
