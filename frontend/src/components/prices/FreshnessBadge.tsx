// ============================================================
// Fichier : frontend/src/components/prices/FreshnessBadge.tsx
// Étape : P1 – Comparaison prix
// Rôle : Badge fraîcheur <24h / <72h / stale
// ============================================================

import { useTranslation } from 'react-i18next';
import { Badge } from '@/components/ui/Badge';
import { freshnessLevel } from '@/utils/priceQuality';

interface FreshnessBadgeProps {
  priceDate: string;
}

export function FreshnessBadge({ priceDate }: FreshnessBadgeProps) {
  const { t } = useTranslation();
  const level = freshnessLevel(priceDate);
  const variant = level === 'fresh' ? 'success' : level === 'recent' ? 'warning' : 'neutral';

  return <Badge variant={variant}>{t(`prices.freshness_${level}`)}</Badge>;
}
