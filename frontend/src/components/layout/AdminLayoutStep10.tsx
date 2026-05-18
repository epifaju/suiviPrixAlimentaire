import { Outlet } from 'react-router-dom';
import { PwaFooter } from '@/components/pwa/PwaFooter';
import { Navbar } from './Navbar';
import { SidebarStep10 } from './SidebarStep10';

export function AdminLayoutStep10() {
  return (
    <span className="flex min-h-screen flex-col bg-slate-50">
      <Navbar />
      <span className="mx-auto flex w-full max-w-7xl flex-1 gap-0 px-0">
        <SidebarStep10 />
        <main className="flex flex-1 flex-col px-4 py-6">
          <Outlet />
          <PwaFooter />
        </main>
      </span>
    </span>
  );
}
