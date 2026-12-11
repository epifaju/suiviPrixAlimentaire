import { Menu, ShoppingBasket, User } from 'lucide-react';
import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useCities } from '@/api/useCities';
import { useSelectedCity } from '@/hooks/useSelectedCity';
import { useLogout } from '@/api/useAuth';
import { Button } from '@/components/ui/Button';
import { Select } from '@/components/ui/Select';
import { useAuthStore } from '@/store/authStore';
import { useBasketStore } from '@/store/basketStore';
import { useUiStore } from '@/store/uiStore';
import { hasMinRole } from '@/lib/roles';

export function Navbar() {
  const { t, i18n } = useTranslation();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const { data: cities = [] } = useCities();
  const { cityId } = useSelectedCity();
  const { setCity, language, setLanguage } = useUiStore();
  const { isAuthenticated, user } = useAuthStore();
  const basketCount = useBasketStore((s) => s.items.length);
  const logout = useLogout();

  const { t: tPhase2 } = useTranslation('phase2');
  const links = [
    { to: '/', label: t('nav.home') },
    { to: '/produits', label: t('nav.products') },
    { to: '/panier', label: t('nav.basket') },
    { to: '/observatoire', label: tPhase2('nav.insights') },
    { to: '/contribuer', label: tPhase2('nav.contribute') },
  ];

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200 bg-white shadow-sm">
      <nav className="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-3">
        <Link to="/" className="text-lg font-bold text-primary">
          {t('common.app_title')}
        </Link>

        <button
          type="button"
          className="min-h-touch min-w-touch rounded-lg p-2 md:hidden"
          onClick={() => setOpen((v) => !v)}
          aria-label={t('nav.menu')}
        >
          <Menu />
        </button>

        <section className="hidden items-center gap-4 md:flex">
          {links.map((link) => (
            <NavLink
              key={link.to}
              to={link.to}
              className={({ isActive }) =>
                isActive ? 'font-semibold text-primary' : 'text-slate-600 hover:text-primary'
              }
            >
              {link.label}
            </NavLink>
          ))}
        </section>

        <section className="flex items-center gap-2">
          <Select
            aria-label={t('nav.city')}
            className="max-w-[140px]"
            value={cityId != null ? String(cityId) : ''}
            options={cities.filter((c) => c.id > 0).map((c) => ({ value: String(c.id), label: c.name }))}
            onChange={(v) => {
              const city = cities.find((c) => String(c.id) === v);
              if (city) setCity(city);
            }}
          />
          <Select
            aria-label={t('nav.language')}
            className="max-w-[80px]"
            value={language}
            options={[
              { value: 'fr', label: 'FR' },
              { value: 'pt', label: 'PT' },
            ]}
            onChange={(v) => {
              setLanguage(v as 'fr' | 'pt');
              void i18n.changeLanguage(v);
            }}
          />
          <Link to="/panier" className="relative min-h-touch min-w-touch rounded-lg p-2">
            <ShoppingBasket />
            {basketCount > 0 && (
              <span className="absolute -right-1 -top-1 rounded-full bg-accent px-1.5 text-xs text-white">
                {basketCount}
              </span>
            )}
          </Link>
          {isAuthenticated ? (
            <>
              <Button variant="ghost" size="sm" onClick={() => navigate('/profil')}>
                <User className="h-4 w-4" />
                <span className="hidden sm:inline">{user?.fullName}</span>
              </Button>
              {hasMinRole(user?.role, 'ADMIN') && (
                <Button variant="secondary" size="sm" onClick={() => navigate('/admin/dashboard')}>
                  Admin
                </Button>
              )}
              <Button variant="ghost" size="sm" loading={logout.isPending} onClick={() => logout.mutate()}>
                {t('auth.logout')}
              </Button>
            </>
          ) : (
            <Button size="sm" onClick={() => navigate('/connexion')}>
              {t('auth.login')}
            </Button>
          )}
        </section>
      </nav>

      {open && (
        <section className="border-t border-slate-100 px-4 py-3 md:hidden">
          {links.map((link) => (
            <NavLink
              key={link.to}
              to={link.to}
              onClick={() => setOpen(false)}
              className="block min-h-touch py-2 text-base"
            >
              {link.label}
            </NavLink>
          ))}
        </section>
      )}
    </header>
  );
}
