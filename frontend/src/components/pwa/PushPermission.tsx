import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { usePushSubscribe, useVapidPublicKey } from '@/api/usePush';
import { Button } from '@/components/ui/Button';
import { useServiceWorker } from '@/hooks/useServiceWorker';
import { subscribeToPush } from '@/lib/pushClient';
import { useAuthStore } from '@/store/authStore';

export function PushPermission() {
  const { t } = useTranslation();
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  useServiceWorker();
  const { data: vapid } = useVapidPublicKey();
  const subscribe = usePushSubscribe();
  const [dismissed, setDismissed] = useState(() => localStorage.getItem('push-dismissed') === '1');

  const handleEnable = async () => {
    if (!vapid?.publicKey) return;
    const sub = await subscribeToPush(vapid.publicKey);
    if (!sub) return;
    await subscribe.mutateAsync(sub);
    setDismissed(true);
    localStorage.setItem('push-dismissed', '1');
  };

  if (!isAuthenticated || dismissed || Notification.permission === 'granted') {
    return null;
  }

  return (
    <aside className="mb-6 rounded-xl border border-secondary/30 bg-secondary/10 p-4">
      <h3 className="font-semibold text-primary">{t('step9.push_title')}</h3>
      <p className="mt-1 text-sm text-slate-600">{t('step9.push_description')}</p>
      <div className="mt-3 flex flex-wrap gap-2">
        <Button size="sm" loading={subscribe.isPending} onClick={() => void handleEnable()}>
          {t('step9.push_enable')}
        </Button>
        <Button
          size="sm"
          variant="ghost"
          onClick={() => {
            setDismissed(true);
            localStorage.setItem('push-dismissed', '1');
          }}
        >
          {t('common.cancel')}
        </Button>
      </div>
    </aside>
  );
}
