import { Badge } from '@/components/ui/Badge';

export function ConfidenceBadge({ score }: { score: number }) {
  if (score < 0.5) return <Badge variant="danger">{score.toFixed(2)}</Badge>;
  if (score < 0.75) return <Badge variant="warning">{score.toFixed(2)}</Badge>;
  return <Badge variant="success">{score.toFixed(2)}</Badge>;
}
