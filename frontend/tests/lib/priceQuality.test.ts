// ============================================================
// Fichier : frontend/tests/lib/priceQuality.test.ts
// Étape : P1 – Comparaison prix
// Rôle : Tests unitaires confidenceLevel / freshnessLevel / hoursSince
// ============================================================

import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { confidenceLevel, freshnessLevel, hoursSince } from '@/utils/priceQuality';

describe('priceQuality', () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-03-10T12:00:00.000Z'));
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('classifie la confiance high / medium / low', () => {
    expect(confidenceLevel(0.8)).toBe('high');
    expect(confidenceLevel(0.95)).toBe('high');
    expect(confidenceLevel(0.5)).toBe('medium');
    expect(confidenceLevel(0.79)).toBe('medium');
    expect(confidenceLevel(0.49)).toBe('low');
    expect(confidenceLevel(0)).toBe('low');
  });

  it('calcule hoursSince et renvoie Infinity pour date invalide', () => {
    expect(hoursSince('2026-03-10T10:00:00.000Z')).toBeCloseTo(2, 5);
    expect(hoursSince('not-a-date')).toBe(Number.POSITIVE_INFINITY);
  });

  it('classifie la fraîcheur fresh / recent / stale', () => {
    expect(freshnessLevel('2026-03-10T06:00:00.000Z')).toBe('fresh');
    expect(freshnessLevel('2026-03-09T00:00:00.000Z')).toBe('recent');
    expect(freshnessLevel('2026-03-06T12:00:00.000Z')).toBe('stale');
  });
});
