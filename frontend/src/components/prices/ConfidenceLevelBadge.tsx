// ============================================================
// Fichier : frontend/src/components/prices/ConfidenceLevelBadge.tsx
// Étape : P1 – Comparaison prix
// Rôle : Badge confiance ≥0.8 / 0.5–0.8 / <0.5
// ============================================================

import { useTranslation } from 'react-i18next';
import { Badge } from '@/components/ui/Badge';
import { confidenceLevel } from '@/utils/priceQuality';

interface ConfidenceLevelBadgeProps {
  score: number;
}

export function ConfidenceLevelBadge({ score }: ConfidenceLevelBadgeProps) {
  const { t } = useTranslation();
  const level = confidenceLevel(score);
  const variant = level === 'high' ? 'success' : level === 'medium' ? 'warning' : 'danger';

  return (
    <Badge variant={variant}>
      {t(`prices.confidence_${level}`)} ({score.toFixed(2)})
    </Badge>
  );
}
