// ============================================================
// Fichier : frontend/src/utils/pilotKpis.ts
// Étape   : Vague P2 – Indicateurs pilote
// Rôle    : Seuils PILOT.md §6 et helpers d'évaluation KPI
// ============================================================

/** Seuils minimums du pilote (docs/PILOT.md §6). */
export const PILOT_KPI_THRESHOLDS = {
  entriesPerDay: 20,
  validationRatePct: 80,
  activeMarkets: 3,
  weeklyActiveUsers: 10,
} as const;

export type PilotKpiKey =
  | 'totalEntriesToday'
  | 'approvalRate'
  | 'activeMarketsToday'
  | 'weeklyActiveUsers';

export function meetsPilotThreshold(value: number, threshold: number): boolean {
  return value >= threshold;
}
