import type { MarketPriceDto, PriceHistoryPointDto } from '@/types/price';
import { GAP_DAYS_THRESHOLD } from './chartConstants';

export function sortMarketsByAvgPrice(markets: MarketPriceDto[]): MarketPriceDto[] {
  return [...markets].sort((a, b) => a.avgPrice - b.avgPrice);
}

export function isCheapestMarket(marketName: string, markets: MarketPriceDto[]): boolean {
  const sorted = sortMarketsByAvgPrice(markets);
  return sorted[0]?.marketName === marketName;
}

export function parseChartDate(iso: string): Date {
  return new Date(`${iso}T12:00:00`);
}

export function formatAxisDate(iso: string, days: number, locale: string): string {
  const date = parseChartDate(iso);
  if (days <= 30) {
    return new Intl.DateTimeFormat(locale, { day: '2-digit', month: '2-digit' }).format(date);
  }
  return new Intl.DateTimeFormat(locale, { day: '2-digit', month: 'short' }).format(date);
}

export function interpolateColor(ratio: number): string {
  const t = Math.min(1, Math.max(0, ratio));
  const r = Math.round(39 + t * (231 - 39));
  const g = Math.round(174 + t * (76 - 174));
  const b = Math.round(96 + t * (60 - 96));
  return `rgb(${r}, ${g}, ${b})`;
}

export interface GapRange {
  start: string;
  end: string;
}

export function findGapRanges(points: PriceHistoryPointDto[], threshold = GAP_DAYS_THRESHOLD): GapRange[] {
  if (points.length < 2) return [];
  const sorted = [...points].sort((a, b) => a.date.localeCompare(b.date));
  const gaps: GapRange[] = [];
  let gapStart: string | null = null;

  for (let i = 1; i < sorted.length; i++) {
    const prev = parseChartDate(sorted[i - 1]!.date);
    const curr = parseChartDate(sorted[i]!.date);
    const diffDays = Math.round((curr.getTime() - prev.getTime()) / 86_400_000);

    if (diffDays > 1) {
      if (!gapStart) gapStart = sorted[i - 1]!.date;
      if (diffDays > threshold) {
        gaps.push({ start: gapStart, end: sorted[i]!.date });
        gapStart = null;
      }
    } else if (gapStart && diffDays === 1) {
      const span =
        Math.round(
          (parseChartDate(sorted[i]!.date).getTime() - parseChartDate(gapStart).getTime()) / 86_400_000,
        ) + 1;
      if (span > threshold) {
        gaps.push({ start: gapStart, end: sorted[i - 1]!.date });
      }
      gapStart = null;
    }
  }
  return gaps;
}

export type HeatmapCell = { day: number; hour: number; count: number };

export function buildHeatmapGrid(cells: HeatmapCell[]): number[][] {
  const grid = Array.from({ length: 7 }, () => Array(24).fill(0));
  for (const cell of cells) {
    if (cell.day >= 0 && cell.day < 7 && cell.hour >= 0 && cell.hour < 24) {
      grid[cell.day]![cell.hour] = cell.count;
    }
  }
  return grid;
}

export function heatmapIntensity(count: number, max: number): number {
  if (max <= 0) return 0;
  return Math.min(1, count / max);
}
