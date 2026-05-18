import clsx from 'clsx';
import { useMemo, useState } from 'react';
import type { ReactNode, SelectHTMLAttributes } from 'react';

export interface SelectOption {
  value: string;
  label: string;
}

interface SelectProps extends Omit<SelectHTMLAttributes<HTMLSelectElement>, 'onChange'> {
  label?: string;
  error?: string;
  options: SelectOption[];
  searchable?: boolean;
  onChange?: (value: string) => void;
}

export function Select({
  label,
  error,
  options,
  searchable = false,
  className,
  id,
  value,
  onChange,
  ...props
}: SelectProps) {
  const [search, setSearch] = useState('');
  const filtered = useMemo(() => {
    if (!searchable || !search) return options;
    return options.filter((o) => o.label.toLowerCase().includes(search.toLowerCase()));
  }, [options, searchable, search]);

  return (
    <Wrapper>
      {label && (
        <label htmlFor={id} className="mb-1 block text-sm font-medium text-slate-700">
          {label}
        </label>
      )}
      {searchable && (
        <input
          type="search"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="mb-2 min-h-touch w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
        />
      )}
      <select
        id={id}
        value={value}
        onChange={(e) => onChange?.(e.target.value)}
        className={clsx(
          'min-h-touch w-full rounded-lg border bg-white px-3 py-2 text-base',
          error ? 'border-red-500' : 'border-slate-300',
          className,
        )}
        {...props}
      >
        {filtered.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
      {error && <p className="mt-1 text-sm text-red-600">{error}</p>}
    </Wrapper>
  );
}

function Wrapper({ children }: { children: ReactNode }) {
  return <div className="w-full">{children}</div>;
}
