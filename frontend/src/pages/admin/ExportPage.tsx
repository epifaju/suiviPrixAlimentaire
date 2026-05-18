import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { downloadExport, loadExportHistory } from '@/api/useAdminExport';
import { useCities } from '@/api/useCities';
import { useProducts } from '@/api/useProducts';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import type { ExportFilters } from '@/types/admin';

export function ExportPage() {
  const { t } = useTranslation('step10');
  const { data: cities } = useCities();
  const { data: products } = useProducts({ size: 100, active: true });
  const [history, setHistory] = useState(loadExportHistory());
  const [loading, setLoading] = useState(false);
  const [filters, setFilters] = useState<ExportFilters>({});
  const [format, setFormat] = useState<'csv' | 'pdf'>('csv');
  const [productIds, setProductIds] = useState<number[]>([]);

  async function handleDownload() {
    setLoading(true);
    try {
      const exportFilters: ExportFilters = {
        ...filters,
        productId: productIds.length === 1 ? productIds[0] : filters.productId,
      };
      await downloadExport(format, exportFilters);
      setHistory(loadExportHistory());
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <h1 className="mb-6 text-2xl font-bold text-primary">{t('export.title')}</h1>

      <Card>
        <form className="grid gap-4 md:grid-cols-2">
          <label className="grid gap-1 text-sm">
            {t('export.date_from')}
            <input
              type="date"
              className="rounded border px-3 py-2"
              value={filters.dateFrom ?? ''}
              onChange={(e) => setFilters((f) => ({ ...f, dateFrom: e.target.value || undefined }))}
            />
          </label>
          <label className="grid gap-1 text-sm">
            {t('export.date_to')}
            <input
              type="date"
              className="rounded border px-3 py-2"
              value={filters.dateTo ?? ''}
              onChange={(e) => setFilters((f) => ({ ...f, dateTo: e.target.value || undefined }))}
            />
          </label>
          <label className="grid gap-1 text-sm">
            {t('export.city')}
            <select
              className="rounded border px-3 py-2"
              value={filters.cityId ?? ''}
              onChange={(e) =>
                setFilters((f) => ({
                  ...f,
                  cityId: e.target.value ? Number(e.target.value) : undefined,
                }))
              }
            >
              <option value="">—</option>
              {cities?.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </label>
          {format === 'csv' && (
            <>
              <label className="grid gap-1 text-sm md:col-span-2">
                {t('export.products')}
                <select
                  multiple
                  className="min-h-[120px] rounded border px-3 py-2"
                  value={productIds.map(String)}
                  onChange={(e) => {
                    const selected = Array.from(e.target.selectedOptions).map((o) => Number(o.value));
                    setProductIds(selected);
                  }}
                >
                  {products?.content.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name}
                    </option>
                  ))}
                </select>
              </label>
              <label className="grid gap-1 text-sm">
                status
                <select
                  className="rounded border px-3 py-2"
                  value={filters.status ?? ''}
                  onChange={(e) =>
                    setFilters((f) => ({ ...f, status: e.target.value || undefined }))
                  }
                >
                  <option value="">—</option>
                  {['PENDING', 'APPROVED', 'REJECTED', 'CORRECTED'].map((s) => (
                    <option key={s} value={s}>
                      {s}
                    </option>
                  ))}
                </select>
              </label>
            </>
          )}
          <label className="grid gap-1 text-sm">
            {t('export.format')}
            <select
              className="rounded border px-3 py-2"
              value={format}
              onChange={(e) => setFormat(e.target.value as 'csv' | 'pdf')}
            >
              <option value="csv">CSV</option>
              <option value="pdf">PDF</option>
            </select>
          </label>
        </form>
        <Button className="mt-4" onClick={() => void handleDownload()} disabled={loading}>
          {t('export.download')}
        </Button>
      </Card>

      <section className="mt-8">
        <h2 className="mb-3 text-lg font-semibold text-slate-800">{t('export.history')}</h2>
        <ul className="space-y-2 text-sm text-slate-600">
          {history.length === 0 ? (
            <li>—</li>
          ) : (
            history.map((h) => (
              <li key={h.id} className="rounded border bg-white px-3 py-2">
                {h.format.toUpperCase()} · {h.filename} · {new Date(h.at).toLocaleString()}
              </li>
            ))
          )}
        </ul>
      </section>
    </>
  );
}
