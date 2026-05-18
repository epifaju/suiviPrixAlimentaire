import { Download, WifiOff } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useInstallPrompt } from '@/pwa/useInstallPrompt';
import { useOfflineSync } from '@/pwa/useOfflineSync';
import { Button } from '@/components/ui/Button';

export function PwaFooter() {
  const { t } = useTranslation('step11');
  const { canInstall, promptInstall } = useInstallPrompt();
  const { pendingCount, isOnline } = useOfflineSync();

  return (
    <footer className="mt-auto border-t bg-white px-4 py-3 text-center text-sm text-slate-600">
      <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-center gap-3">
        {!isOnline && (
          <span className="inline-flex items-center gap-1 text-amber-700">
            <WifiOff className="h-4 w-4" aria-hidden />
            {t('offline.mode')}
          </span>
        )}
        {pendingCount > 0 && (
          <span className="rounded-full bg-amber-100 px-3 py-1 text-xs font-medium text-amber-900">
            {t('offline.pending', { count: pendingCount })}
          </span>
        )}
        {canInstall && (
          <Button variant="ghost" size="sm" onClick={() => void promptInstall()}>
            <Download className="mr-1 h-4 w-4" aria-hidden />
            {t('install.button')}
          </Button>
        )}
        <span>{t('footer.tagline')}</span>
      </div>
    </footer>
  );
}

