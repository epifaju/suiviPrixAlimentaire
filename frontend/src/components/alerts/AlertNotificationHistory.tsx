import { useTranslation } from 'react-i18next';
import { Card } from '@/components/ui/Card';
import { Spinner } from '@/components/ui/Spinner';
import { formatPrice } from '@/lib/format';
import type { AlertNotificationResponse } from '@/types/alertNotification';

interface AlertNotificationHistoryProps {
  notifications: AlertNotificationResponse[] | undefined;
  isLoading?: boolean;
}

export function AlertNotificationHistory({ notifications, isLoading }: AlertNotificationHistoryProps) {
  const { t } = useTranslation();

  if (isLoading) return <Spinner size="sm" />;

  if (!notifications?.length) {
    return <p className="text-sm text-slate-500">{t('step9.no_notifications')}</p>;
  }

  return (
    <ul className="space-y-2">
      {notifications.map((n) => (
        <li key={n.id}>
          <Card>
            <p className="font-medium">{n.productName}</p>
            <p className="text-sm text-slate-600">
              {new Date(n.triggeredAt).toLocaleString()} · {formatPrice(n.priceValue)} ·{' '}
              {n.sent ? t('step9.sent') : t('step9.pending_send')}
            </p>
          </Card>
        </li>
      ))}
    </ul>
  );
}
