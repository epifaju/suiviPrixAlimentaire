import { useTranslation } from 'react-i18next';
import { useAlertNotifications, useAlerts, useCreateAlert, useDeleteAlert, useToggleAlert } from '@/api/useAlerts';
import { AlertForm } from '@/components/alerts/AlertForm';
import { AlertList } from '@/components/alerts/AlertList';
import { AlertNotificationHistory } from '@/components/alerts/AlertNotificationHistory';
import { Layout } from '@/components/layout/Layout';
import { Card } from '@/components/ui/Card';
import { PushPermission } from '@/components/pwa/PushPermission';
import { useToast } from '@/components/ui/Toast';
import { useState } from 'react';

export function AlertsPageContent() {
  const { t } = useTranslation();
  const toast = useToast();
  const { data: alerts, isLoading } = useAlerts();
  const { data: notifications, isLoading: loadingNotif } = useAlertNotifications();
  const createAlert = useCreateAlert();
  const toggleAlert = useToggleAlert();
  const deleteAlert = useDeleteAlert();
  const [togglingId, setTogglingId] = useState<number | undefined>();

  return (
    <Layout>
      <h1 className="mb-6 text-2xl font-bold text-primary">{t('nav.my_alerts')}</h1>
      <PushPermission />

      <Card className="mb-8" header={t('step9.create_alert')}>
        <AlertForm
          loading={createAlert.isPending}
          onSubmit={async (body) => {
            await createAlert.mutateAsync(body);
            toast.show('success', t('step9.alert_created'));
          }}
        />
      </Card>

      <section className="mb-8">
        <h2 className="mb-4 text-lg font-semibold">{t('step9.my_alerts')}</h2>
        {isLoading ? (
          <p>{t('common.loading')}</p>
        ) : (
          <AlertList
            alerts={alerts ?? []}
            togglingId={togglingId}
            onToggle={async (id, active) => {
              setTogglingId(id);
              try {
                await toggleAlert.mutateAsync({ id, active });
              } finally {
                setTogglingId(undefined);
              }
            }}
            onDelete={(id) => deleteAlert.mutate(id)}
          />
        )}
      </section>

      <section>
        <h2 className="mb-4 text-lg font-semibold">{t('step9.notification_history')}</h2>
        <AlertNotificationHistory notifications={notifications} isLoading={loadingNotif} />
      </section>
    </Layout>
  );
}
