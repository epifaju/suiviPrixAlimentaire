import { useTranslation } from 'react-i18next';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { localizedProductName } from '@/lib/productLabels';
import type { AlertResponse } from '@/types/alert';

interface AlertListProps {
  alerts: AlertResponse[];
  onToggle: (id: number, active: boolean) => void;
  onDelete: (id: number) => void;
  togglingId?: number;
}

export function AlertList({ alerts, onToggle, onDelete, togglingId }: AlertListProps) {
  const { t, i18n } = useTranslation();

  if (!alerts.length) {
    return <p className="text-sm text-slate-500">{t('step9.no_alerts')}</p>;
  }

  return (
    <ul className="grid gap-4">
      {alerts.map((alert) => (
        <li key={alert.id}>
          <Card
            header={
              <span className="flex flex-wrap items-center justify-between gap-2">
                {localizedProductName(
                  alert.product.name,
                  alert.product.namePt,
                  i18n.language,
                )}
                <Badge variant={alert.isActive ? 'success' : 'neutral'}>
                  {alert.isActive ? t('step9.active') : t('step9.inactive')}
                </Badge>
              </span>
            }
          >
            <p className="text-sm text-slate-600">
              {alert.thresholdType} · {alert.thresholdValue} · {alert.channel}
            </p>
            {alert.market && (
              <p className="text-sm">
                {t('markets.title')}: {alert.market.name}
              </p>
            )}
            <div className="mt-3 flex flex-wrap gap-2">
              <Button
                size="sm"
                variant="secondary"
                loading={togglingId === alert.id}
                onClick={() => onToggle(alert.id, !alert.isActive)}
              >
                {alert.isActive ? t('step9.deactivate') : t('step9.activate')}
              </Button>
              <Button size="sm" variant="danger" onClick={() => onDelete(alert.id)}>
                {t('common.delete')}
              </Button>
            </div>
          </Card>
        </li>
      ))}
    </ul>
  );
}
