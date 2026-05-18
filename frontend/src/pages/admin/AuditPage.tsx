import { useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useAdminAuditLogs } from '@/api/useAdminAudit';
import { DataTable } from '@/components/ui/DataTable';
import { Button } from '@/components/ui/Button';
import { Pagination } from '@/components/ui/Pagination';
import type { AuditLogResponse } from '@/types/admin';

export function AuditPage() {
  const { t } = useTranslation('step10');
  const [action, setAction] = useState('');
  const [userId, setUserId] = useState('');
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const [page, setPage] = useState(0);

  const { data, isLoading } = useAdminAuditLogs(
    action || undefined,
    userId ? Number(userId) : undefined,
    from || undefined,
    to || undefined,
    page,
    20,
  );

  const columns = useMemo(
    () => [
      {
        id: 'createdAt',
        header: t('audit.columns.date'),
        render: (r: AuditLogResponse) => new Date(r.createdAt).toLocaleString(),
      },
      {
        id: 'user',
        header: t('audit.columns.user'),
        render: (r: AuditLogResponse) => r.userFullName ?? r.userEmail ?? '—',
      },
      { id: 'action', header: t('audit.columns.action'), render: (r: AuditLogResponse) => r.action },
      {
        id: 'entity',
        header: t('audit.columns.entity'),
        render: (r: AuditLogResponse) =>
          [r.entityType, r.entityId].filter(Boolean).join(' #') || '—',
      },
      { id: 'ip', header: t('audit.columns.ip'), render: (r: AuditLogResponse) => r.ipAddress ?? '—' },
    ],
    [t],
  );

  function exportCsv() {
    const rows = data?.content ?? [];
    const header = ['date', 'user', 'action', 'entity', 'ip'];
    const lines = [
      header.join(','),
      ...rows.map((r) =>
        [
          r.createdAt,
          r.userEmail ?? '',
          r.action,
          `${r.entityType ?? ''}:${r.entityId ?? ''}`,
          r.ipAddress ?? '',
        ]
          .map((c) => `"${String(c).replace(/"/g, '""')}"`)
          .join(','),
      ),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `audit_logs_${new Date().toISOString().slice(0, 10)}.csv`;
    link.click();
    URL.revokeObjectURL(url);
  }

  return (
    <>
      <header className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-2xl font-bold text-primary">{t('audit.title')}</h1>
        <Button variant="secondary" onClick={exportCsv}>
          {t('audit.export_csv')}
        </Button>
      </header>

      <div className="mb-4 grid gap-3 md:grid-cols-4">
        <input
          className="rounded border px-3 py-2"
          placeholder={t('audit.filter_action')}
          value={action}
          onChange={(e) => setAction(e.target.value)}
        />
        <input
          className="rounded border px-3 py-2"
          placeholder={t('audit.filter_user')}
          value={userId}
          onChange={(e) => setUserId(e.target.value)}
        />
        <input
          type="date"
          className="rounded border px-3 py-2"
          value={from}
          onChange={(e) => setFrom(e.target.value)}
        />
        <input
          type="date"
          className="rounded border px-3 py-2"
          value={to}
          onChange={(e) => setTo(e.target.value)}
        />
      </div>

      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        rowKey={(r) => r.id}
      />
      {data && (
        <Pagination page={page} totalPages={data.totalPages} total={data.total} onPageChange={setPage} />
      )}
    </>
  );
}
