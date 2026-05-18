import { useTranslation } from 'react-i18next';
import { Button } from './Button';

interface PaginationProps {
  page: number;
  totalPages: number;
  total: number;
  onPageChange: (page: number) => void;
}

export function Pagination({ page, totalPages, total, onPageChange }: PaginationProps) {
  const { t } = useTranslation();
  if (totalPages <= 1) return null;

  return (
    <nav className="flex flex-col items-center justify-between gap-3 sm:flex-row" aria-label="pagination">
      <p className="text-sm text-slate-600">
        {t('common.pagination_info', { page: page + 1, totalPages, total })}
      </p>
      <span className="flex gap-2">
        <Button variant="secondary" size="sm" disabled={page <= 0} onClick={() => onPageChange(page - 1)}>
          {t('common.previous')}
        </Button>
        <Button variant="secondary" size="sm" disabled={page >= totalPages - 1} onClick={() => onPageChange(page + 1)}>
          {t('common.next')}
        </Button>
      </span>
    </nav>
  );
}
