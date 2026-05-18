import { apiClient } from '@/lib/apiClient';
import type { ExportFilters, ExportHistoryEntry } from '@/types/admin';

const HISTORY_KEY = 'foodprice_export_history';

export function loadExportHistory(): ExportHistoryEntry[] {
  try {
    const raw = localStorage.getItem(HISTORY_KEY);
    return raw ? (JSON.parse(raw) as ExportHistoryEntry[]) : [];
  } catch {
    return [];
  }
}

export function pushExportHistory(entry: ExportHistoryEntry) {
  const list = [entry, ...loadExportHistory()].slice(0, 5);
  localStorage.setItem(HISTORY_KEY, JSON.stringify(list));
  return list;
}

export async function downloadExport(format: 'csv' | 'pdf', filters: ExportFilters) {
  const path = format === 'csv' ? '/api/v1/admin/export/csv' : '/api/v1/admin/export/pdf';
  const params =
    format === 'csv'
      ? filters
      : { dateFrom: filters.dateFrom, dateTo: filters.dateTo, cityId: filters.cityId };

  const response = await apiClient.get(path, { params, responseType: 'blob' });
  const disposition = response.headers['content-disposition'] as string | undefined;
  const match = disposition?.match(/filename="?([^"]+)"?/);
  const filename = match?.[1] ?? `export.${format}`;

  const url = URL.createObjectURL(response.data);
  const link = document.createElement('a');
  link.href = url;
  link.download = filename;
  link.click();
  URL.revokeObjectURL(url);

  pushExportHistory({
    id: crypto.randomUUID(),
    format,
    filename,
    at: new Date().toISOString(),
  });

  return filename;
}
