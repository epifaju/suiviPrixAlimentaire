// ============================================================
// Fichier : frontend/src/utils/priceQuality.ts
// Étape : P1 – Comparaison prix (confiance / fraîcheur)
// Rôle : Niveaux de confiance et fraîcheur pour badges et tri
// ============================================================

export type ConfidenceLevel = 'high' | 'medium' | 'low';
export type FreshnessLevel = 'fresh' | 'recent' | 'stale';

export function confidenceLevel(score: number): ConfidenceLevel {
  if (score >= 0.8) return 'high';
  if (score >= 0.5) return 'medium';
  return 'low';
}

export function hoursSince(isoDate: string): number {
  const ts = new Date(isoDate).getTime();
  if (Number.isNaN(ts)) return Number.POSITIVE_INFINITY;
  return (Date.now() - ts) / (1000 * 60 * 60);
}

export function freshnessLevel(priceDate: string): FreshnessLevel {
  const hours = hoursSince(priceDate);
  if (hours < 24) return 'fresh';
  if (hours < 72) return 'recent';
  return 'stale';
}
