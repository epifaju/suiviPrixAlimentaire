import {
  AlertTriangle,
  BarChart3,
  ClipboardList,
  Download,
  MapPin,
  Package,
  Shield,
  UserCheck,
  Users,
} from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { NavLink } from 'react-router-dom';
import { hasMinRole } from '@/lib/roles';
import { useAuthStore } from '@/store/authStore';
import type { UserRole } from '@/types/common';
import clsx from 'clsx';

const links: { to: string; icon: typeof BarChart3; labelKey: string; ns?: string; minRole: UserRole }[] = [
  { to: '/admin/dashboard', icon: BarChart3, labelKey: 'nav.dashboard', minRole: 'ANALYST' },
  { to: '/admin/validations', icon: ClipboardList, labelKey: 'nav.validations', minRole: 'VALIDATOR' },
  { to: '/admin/ruptures', icon: AlertTriangle, labelKey: 'nav.stock_shortages', minRole: 'VALIDATOR' },
  { to: '/admin/produits', icon: Package, labelKey: 'nav.admin_products', minRole: 'ADMIN' },
  { to: '/admin/marches', icon: MapPin, labelKey: 'nav.admin_markets', minRole: 'ADMIN' },
  { to: '/admin/utilisateurs', icon: Users, labelKey: 'nav.admin_users', minRole: 'ADMIN' },
  { to: '/admin/assignations', icon: UserCheck, labelKey: 'nav.admin_assignments', minRole: 'ADMIN' },
  { to: '/admin/export', icon: Download, labelKey: 'nav.export', ns: 'step10', minRole: 'ANALYST' },
  { to: '/admin/regles', icon: Shield, labelKey: 'nav.admin_rules', minRole: 'ADMIN' },
  { to: '/admin/audit', icon: Shield, labelKey: 'nav.admin_audit', minRole: 'ADMIN' },
  { to: '/collecteur/saisie', icon: ClipboardList, labelKey: 'nav.collector_entry', minRole: 'COLLECTOR' },
];
export function SidebarStep10() {
  const { t } = useTranslation(['translation', 'step10']);
  const user = useAuthStore((s) => s.user);

  return (
    <aside className="hidden w-64 shrink-0 border-r border-slate-200 bg-slate-50 p-4 md:block">
      <p className="mb-4 text-xs uppercase tracking-wide text-slate-500">{t('nav.admin_section')}</p>
      <p className="mb-6 rounded-lg bg-white px-3 py-2 text-sm font-medium text-primary">
        {user?.fullName} · {user?.role}
      </p>
      <nav className="flex flex-col gap-1">
        {links
          .filter(({ minRole }) => hasMinRole(user?.role, minRole))
          .map(({ to, icon: Icon, labelKey, ns }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) =>
                clsx(
                  'flex min-h-touch items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium',
                  isActive ? 'bg-primary text-white' : 'text-slate-700 hover:bg-white',
                )
              }
            >
              <Icon className="h-4 w-4" />
              {ns ? t(`${ns}:${labelKey}`) : t(labelKey)}
            </NavLink>
          ))}
      </nav>
    </aside>
  );
}
