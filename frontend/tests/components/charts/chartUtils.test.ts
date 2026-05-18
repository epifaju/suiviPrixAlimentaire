import { describe, expect, it } from 'vitest';
import {
  buildHeatmapGrid,
  findGapRanges,
  formatAxisDate,
  heatmapIntensity,
  interpolateColor,
  isCheapestMarket,
  parseChartDate,
  sortMarketsByAvgPrice,
} from '@/components/charts/chartUtils';
import type { MarketPriceDto } from '@/types/price';

const market = (id: number, name: string, avg: number): MarketPriceDto => ({
  marketId: id,
  marketName: name,
  marketType: 'DAILY',
  cityName: 'Maputo',
  minPrice: avg,
  maxPrice: avg + 5,
  avgPrice: avg,
  unit: 'kg',
  entryCount: 1,
  confidenceScore: 0.9,
  priceDate: '2026-05-16',
  lat: null,
  lng: null,
  distanceKm: null,
});

describe('chartUtils', () => {
  it('sortMarketsByAvgPrice et isCheapestMarket', () => {
    const markets = [market(2, 'B', 90), market(1, 'A', 70), market(3, 'C', 80)];
    expect(sortMarketsByAvgPrice(markets).map((m) => m.marketName)).toEqual(['A', 'C', 'B']);
    expect(isCheapestMarket('A', markets)).toBe(true);
    expect(isCheapestMarket('B', markets)).toBe(false);
  });

  it('parseChartDate et formatAxisDate', () => {
    const date = parseChartDate('2026-05-16');
    expect(date.getFullYear()).toBe(2026);
    expect(formatAxisDate('2026-05-16', 30, 'fr-FR')).toMatch(/\d{2}/);
    expect(formatAxisDate('2026-05-16', 60, 'fr-FR')).toBeTruthy();
  });

  it('interpolateColor borne le ratio', () => {
    expect(interpolateColor(-1)).toBe(interpolateColor(0));
    expect(interpolateColor(2)).toBe(interpolateColor(1));
    expect(interpolateColor(0.5)).toMatch(/^rgb\(/);
  });

  it('findGapRanges détecte les trous', () => {
    const gaps = findGapRanges(
      [
        { date: '2026-05-01', avgPrice: 10, minPrice: 9, maxPrice: 11, entryCount: 1 },
        { date: '2026-05-10', avgPrice: 12, minPrice: 11, maxPrice: 13, entryCount: 1 },
      ],
      3,
    );
    expect(gaps.length).toBeGreaterThan(0);
    expect(findGapRanges([])).toEqual([]);
  });

  it('buildHeatmapGrid et heatmapIntensity', () => {
    const grid = buildHeatmapGrid([
      { day: 1, hour: 8, count: 5 },
      { day: 99, hour: 8, count: 99 },
    ]);
    expect(grid[1]![8]).toBe(5);
    expect(heatmapIntensity(5, 10)).toBe(0.5);
    expect(heatmapIntensity(1, 0)).toBe(0);
  });
});
