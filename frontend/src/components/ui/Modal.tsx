import { X } from 'lucide-react';
import type { ReactNode } from 'react';
import { Button } from './Button';

interface ModalProps {
  open: boolean;
  title: string;
  children: ReactNode;
  footer?: ReactNode;
  onClose: () => void;
}

export function Modal({ open, title, children, footer, onClose }: ModalProps) {
  if (!open) return null;
  return (
    <section className="fixed inset-0 z-50 flex items-end justify-center p-4 sm:items-center" role="dialog" aria-modal>
      <button type="button" className="absolute inset-0 bg-black/50" onClick={onClose} aria-label="close overlay" />
      <article className="relative z-10 w-full max-w-lg rounded-xl bg-white shadow-xl">
        <header className="flex items-center justify-between border-b px-4 py-3">
          <h2 className="text-lg font-semibold text-slate-900">{title}</h2>
          <Button variant="ghost" size="sm" onClick={onClose} aria-label="close">
            <X className="h-5 w-5" />
          </Button>
        </header>
        <section className="max-h-[70vh] overflow-y-auto px-4 py-4">{children}</section>
        {footer && <footer className="border-t px-4 py-3">{footer}</footer>}
      </article>
    </section>
  );
}
