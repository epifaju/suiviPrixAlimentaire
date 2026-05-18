import { useEffect, useState } from 'react';
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import type { UserRole } from '@/types/common';
import { hasMinRole } from '@/lib/roles';
import { useAuthStore } from '@/store/authStore';
import { Spinner } from '@/components/ui/Spinner';

interface ProtectedRouteProps {
  minRole?: UserRole;
  children?: React.ReactNode;
}

export function ProtectedRoute({ minRole = 'USER', children }: ProtectedRouteProps) {
  const location = useLocation();
  const { isAuthenticated, user } = useAuthStore();

  if (!isAuthenticated) {
    return <Navigate to="/connexion" replace state={{ from: location }} />;
  }

  if (!hasMinRole(user?.role, minRole)) {
    return <Navigate to="/403" replace />;
  }

  return children ? <>{children}</> : <Outlet />;
}

export function AuthBootstrap({ children }: { children: React.ReactNode }) {
  const [hydrated, setHydrated] = useState(() => useAuthStore.persist.hasHydrated());
  useEffect(() => useAuthStore.persist.onFinishHydration(() => setHydrated(true)), []);
  if (!hydrated) {
    return (
      <span className="flex min-h-screen items-center justify-center">
        <Spinner size="lg" />
      </span>
    );
  }
  return <>{children}</>;
}
