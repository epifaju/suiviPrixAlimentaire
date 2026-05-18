import clsx from 'clsx';
import type { ElementType, ReactNode } from 'react';

interface CardProps {
  children: ReactNode;
  className?: string;
  header?: ReactNode;
  footer?: ReactNode;
  onClick?: () => void;
}

export function Card({ children, className, header, footer, onClick }: CardProps) {
  const Tag: ElementType = onClick ? 'button' : 'div';
  return (
    <Tag
      type={onClick ? 'button' : undefined}
      onClick={onClick}
      className={clsx(
        'w-full overflow-hidden rounded-xl border border-slate-200 bg-white text-left shadow-sm',
        onClick && 'transition hover:shadow-md focus:outline-none focus:ring-2 focus:ring-secondary/40',
        className,
      )}
    >
      {header && <header className="border-b border-slate-100 px-4 py-3 font-semibold">{header}</header>}
      <section className="px-4 py-4">{children}</section>
      {footer && <footer className="border-t border-slate-100 px-4 py-3 text-sm text-slate-600">{footer}</footer>}
    </Tag>
  );
}
