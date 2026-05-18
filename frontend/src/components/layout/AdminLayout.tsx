import { Outlet } from 'react-router-dom';
import { Navbar } from './Navbar';
import { Sidebar } from './Sidebar';

export function AdminLayout() {
  return (
    <span className="flex min-h-screen flex-col bg-slate-50">
      <Navbar />
      <span className="mx-auto flex w-full max-w-7xl flex-1 gap-0 px-0">
        <Sidebar />
        <main className="flex-1 px-4 py-6">
          <Outlet />
        </main>
      </span>
    </span>
  );
}
