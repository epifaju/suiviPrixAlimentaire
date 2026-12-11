// ============================================================
// Fichier : frontend/tests/components/prices/ConfidenceLevelBadge.test.tsx
// Étape : P1 – Comparaison prix
// Rôle : Badge confiance selon score
// ============================================================

import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { ConfidenceLevelBadge } from '@/components/prices/ConfidenceLevelBadge';

vi.mock('react-i18next', () => ({
  useTranslation: () => ({
    t: (key: string) => key,
  }),
}));

describe('ConfidenceLevelBadge', () => {
  it('affiche la variante success pour un score élevé', () => {
    render(<ConfidenceLevelBadge score={0.91} />);
    const badge = screen.getByText(/prices\.confidence_high/);
    expect(badge).toHaveClass('bg-green-100');
    expect(badge).toHaveTextContent('(0.91)');
  });

  it('affiche la variante danger pour un score faible', () => {
    render(<ConfidenceLevelBadge score={0.2} />);
    expect(screen.getByText(/prices\.confidence_low/)).toHaveClass('bg-red-100');
  });
});
