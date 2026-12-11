import { useTranslation } from 'react-i18next';
import type { EntrySource } from '@/types/price';

const STYLES: Record<EntrySource, string> = {
  COLLECTOR: 'bg-sky-100 text-sky-900',
  COMMUNITY: 'bg-violet-100 text-violet-900',
};

export function EntrySourceBadge({ source }: { source: EntrySource }) {
  const { t } = useTranslation('step10');
  return (
    <span className={`rounded-full px-2 py-0.5 text-xs font-medium ${STYLES[source]}`}>
      {t(`validation.source_${source.toLowerCase()}`)}
    </span>
  );
}
