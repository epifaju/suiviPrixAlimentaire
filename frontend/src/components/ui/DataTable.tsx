import type { ReactNode } from 'react';
import { useTranslation } from 'react-i18next';
import { EmptyState } from './EmptyState';

export interface DataTableColumn<T> {
  id: string;
  header: string;
  sortable?: boolean;
  render: (row: T) => ReactNode;
}

export interface DataTableSort {
  column: string;
  direction: 'asc' | 'desc';
}

interface DataTableProps<T> {
  columns: DataTableColumn<T>[];
  data: T[];
  loading?: boolean;
  rowKey: (row: T) => string | number;
  sort?: DataTableSort;
  onSort?: (sort: DataTableSort) => void;
  emptyTitle?: string;
  emptyDescription?: string;
}

export function DataTable<T>({
  columns,
  data,
  loading,
  rowKey,
  sort,
  onSort,
  emptyTitle,
  emptyDescription,
}: DataTableProps<T>) {
  const { t } = useTranslation('step10');

  const handleSort = (column: DataTableColumn<T>) => {
    if (!column.sortable || !onSort) return;
    const nextDirection =
      sort?.column === column.id && sort.direction === 'asc' ? 'desc' : 'asc';
    onSort({ column: column.id, direction: nextDirection });
  };

  if (!loading && data.length === 0) {
    return (
      <EmptyState
        title={emptyTitle ?? t('table.empty_title')}
        description={emptyDescription ?? t('table.empty_description')}
      />
    );
  }

  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
      <table className="min-w-full text-left text-sm">
        <thead className="border-b bg-slate-50 text-xs uppercase tracking-wide text-slate-600">
          <tr>
            {columns.map((col) => (
              <th key={col.id} className="px-4 py-3 font-semibold">
                {col.sortable ? (
                  <button
                    type="button"
                    className="inline-flex items-center gap-1 hover:text-primary"
                    onClick={() => handleSort(col)}
                  >
                    {col.header}
                    {sort?.column === col.id && (
                      <span aria-hidden>{sort.direction === 'asc' ? '↑' : '↓'}</span>
                    )}
                  </button>
                ) : (
                  col.header
                )}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {loading
            ? Array.from({ length: 5 }).map((_, i) => (
                <tr key={`sk-${i}`} className="border-b border-slate-100">
                  {columns.map((col) => (
                    <td key={col.id} className="px-4 py-3">
                      <span className="block h-4 animate-pulse rounded bg-slate-200" />
                    </td>
                  ))}
                </tr>
              ))
            : data.map((row) => (
                <tr key={rowKey(row)} className="border-b border-slate-100 hover:bg-slate-50">
                  {columns.map((col) => (
                    <td key={col.id} className="px-4 py-3 align-middle">
                      {col.render(row)}
                    </td>
                  ))}
                </tr>
              ))}
        </tbody>
      </table>
    </div>
  );
}
