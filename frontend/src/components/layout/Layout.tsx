import type { ReactNode } from 'react';
import { Navbar } from './Navbar';
import { PwaFooter } from '@/components/pwa/PwaFooter';

export function Layout({ children }: { children: ReactNode }) {
  return (
    <span className="flex min-h-screen flex-col bg-slate-50">
      <Navbar />
      <main className="mx-auto flex w-full max-w-7xl flex-1 flex-col px-4 py-6">{children}</main>
      <PwaFooter />
    </span>
  );
}
