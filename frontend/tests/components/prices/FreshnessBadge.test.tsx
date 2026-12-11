// ============================================================
// Fichier : frontend/tests/components/prices/FreshnessBadge.test.tsx
// Étape : P1 – Comparaison prix
// Rôle : Badge fraîcheur selon priceDate
// ============================================================

import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import { FreshnessBadge } from '@/components/prices/FreshnessBadge';

vi.mock('react-i18next', () => ({
  useTranslation: () => ({
    t: (key: string) => key,
  }),
}));

describe('FreshnessBadge', () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-03-10T12:00:00.000Z'));
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('affiche fresh pour un prix de moins de 24 h', () => {
    render(<FreshnessBadge priceDate="2026-03-10T08:00:00.000Z" />);
    expect(screen.getByText('prices.freshness_fresh')).toHaveClass('bg-green-100');
  });

  it('affiche stale pour un prix ancien', () => {
    render(<FreshnessBadge priceDate="2026-03-01T12:00:00.000Z" />);
    expect(screen.getByText('prices.freshness_stale')).toHaveClass('bg-slate-100');
  });
});
