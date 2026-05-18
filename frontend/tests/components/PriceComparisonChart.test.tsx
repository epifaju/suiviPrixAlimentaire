import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { PriceComparisonChart } from '@/components/charts/PriceComparisonChart';
import { isCheapestMarket, sortMarketsByAvgPrice } from '@/components/charts/chartUtils';
import type { MarketPriceDto } from '@/types/price';

vi.mock('react-i18next', () => ({
  useTranslation: () => ({ t: (key: string) => key }),
}));

vi.mock('@/store/uiStore', () => ({
  useUiStore: (selector: (s: { language: string }) => string) => selector({ language: 'fr' }),
}));

vi.mock('recharts', async (importOriginal) => {
  const actual = await importOriginal<typeof import('recharts')>();
  return {
    ...actual,
    ResponsiveContainer: ({ children }: { children: React.ReactNode }) => (
      <div data-testid="bar-chart">{children}</div>
    ),
  };
});

const baseMarket = {
  marketType: 'DAILY' as const,
  cityName: 'Maputo',
  unit: 'kg',
  entryCount: 2,
  confidenceScore: 0.9,
  priceDate: '2026-05-16',
  lat: null,
  lng: null,
  distanceKm: null,
};

const markets: MarketPriceDto[] = [
  {
    ...baseMarket,
    marketId: 2,
    marketName: 'Marché B',
    minPrice: 90,
    maxPrice: 95,
    avgPrice: 92,
  },
  {
    ...baseMarket,
    marketId: 3,
    marketName: 'Marché C',
    minPrice: 80,
    maxPrice: 85,
    avgPrice: 82,
  },
  {
    ...baseMarket,
    marketId: 1,
    marketName: 'Marché A',
    minPrice: 70,
    maxPrice: 75,
    avgPrice: 72,
    entryCount: 3,
    confidenceScore: 0.95,
  },
];

describe('PriceComparisonChart', () => {
  it('affiche les marchés triés par prix croissant', () => {
    const sorted = sortMarketsByAvgPrice(markets);
    expect(sorted.map((m) => m.marketName)).toEqual(['Marché A', 'Marché C', 'Marché B']);

    render(<PriceComparisonChart markets={markets} />);
    expect(screen.getByTestId('bar-chart')).toBeInTheDocument();
  });

  it('affiche le badge meilleur prix sur le premier marché', () => {
    expect(isCheapestMarket('Marché A', markets)).toBe(true);
    expect(isCheapestMarket('Marché B', markets)).toBe(false);
  });
});
