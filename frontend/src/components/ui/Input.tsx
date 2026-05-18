import clsx from 'clsx';
import type { InputHTMLAttributes, ReactNode } from 'react';

interface InputProps extends Omit<InputHTMLAttributes<HTMLInputElement>, 'prefix'> {
  label?: string;
  error?: string;
  helpText?: string;
  prefix?: ReactNode;
  suffix?: ReactNode;
}

export function Input({ label, error, helpText, prefix, suffix, className, id, ...props }: InputProps) {
  const inputId = id ?? props.name;
  return (
    <div className="w-full">
      {label && (
        <label htmlFor={inputId} className="mb-1 block text-sm font-medium text-slate-700">
          {label}
        </label>
      )}
      <div className="relative flex items-center">
        {prefix && <span className="pointer-events-none absolute left-3 text-slate-400">{prefix}</span>}
        <input
          id={inputId}
          className={clsx(
            'min-h-touch w-full rounded-lg border bg-white px-3 py-2 text-base outline-none transition focus:border-secondary focus:ring-2 focus:ring-secondary/30',
            error ? 'border-red-500' : 'border-slate-300',
            prefix && 'pl-10',
            suffix && 'pr-10',
            className,
          )}
          {...props}
        />
        {suffix && <span className="pointer-events-none absolute right-3 text-slate-400">{suffix}</span>}
      </div>
      {error && <p className="mt-1 text-sm text-red-600">{error}</p>}
      {!error && helpText && <p className="mt-1 text-sm text-slate-500">{helpText}</p>}
    </div>
  );
}
