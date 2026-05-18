import { Navigate, Route, Routes } from 'react-router-dom';
import { AuthBootstrap } from '@/components/layout/ProtectedRoute';
import { AdminLayout } from '@/components/layout/AdminLayout';
import { ProtectedRoute } from '@/components/layout/ProtectedRoute';
import { HomePage } from '@/pages/HomePage';
import { ProductSearchPage } from '@/pages/ProductSearchPage';
import { PriceComparisonPage } from '@/pages/PriceComparisonPage';
import { PriceHistoryPage } from '@/pages/PriceHistoryPage';
import { MarketDetailPage } from '@/pages/MarketDetailPage';
import { BasketPage } from '@/pages/BasketPage';
import { ForbiddenPage } from '@/pages/ForbiddenPage';
import { LoginPage } from '@/pages/auth/LoginPage';
import { ProfilePage } from '@/pages/auth/ProfilePage';
import { AlertsPage } from '@/pages/auth/AlertsPage';
import { CollectorEntryPage } from '@/pages/collector/CollectorEntryPage';
import { DashboardPage } from '@/pages/admin/DashboardPage';
import { AdminValidationsPage } from '@/pages/admin/AdminValidationsPage';
import { AdminPlaceholderPage } from '@/pages/admin/AdminPlaceholderPage';

export default function App() {
  return (
    <AuthBootstrap>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/produits" element={<ProductSearchPage />} />
        <Route path="/prix/:productId" element={<PriceComparisonPage />} />
        <Route path="/historique/:productId/:marketId" element={<PriceHistoryPage />} />
        <Route path="/marche/:marketId" element={<MarketDetailPage />} />
        <Route path="/panier" element={<BasketPage />} />
        <Route path="/connexion" element={<LoginPage />} />
        <Route path="/403" element={<ForbiddenPage />} />

        <Route element={<ProtectedRoute minRole="USER" />}>
          <Route path="/profil" element={<ProfilePage />} />
          <Route path="/alertes" element={<AlertsPage />} />
        </Route>

        <Route element={<ProtectedRoute minRole="COLLECTOR" />}>
          <Route element={<AdminLayout />}>
            <Route path="/collecteur/saisie" element={<CollectorEntryPage />} />
            <Route path="/collecteur" element={<Navigate to="/collecteur/saisie" replace />} />
          </Route>
        </Route>

        <Route element={<ProtectedRoute minRole="VALIDATOR" />}>
          <Route element={<AdminLayout />}>
            <Route path="/admin/validations" element={<AdminValidationsPage />} />
          </Route>
        </Route>

        <Route element={<ProtectedRoute minRole="ADMIN" />}>
          <Route element={<AdminLayout />}>
            <Route path="/admin" element={<Navigate to="/admin/dashboard" replace />} />
            <Route path="/admin/dashboard" element={<DashboardPage />} />
            <Route
              path="/admin/produits"
              element={<AdminPlaceholderPage titleKey="nav.admin_products" />}
            />
            <Route
              path="/admin/marches"
              element={<AdminPlaceholderPage titleKey="nav.admin_markets" />}
            />
            <Route
              path="/admin/utilisateurs"
              element={<AdminPlaceholderPage titleKey="nav.admin_users" />}
            />
            <Route
              path="/admin/regles"
              element={<AdminPlaceholderPage titleKey="nav.admin_rules" />}
            />
            <Route
              path="/admin/audit"
              element={<AdminPlaceholderPage titleKey="nav.admin_audit" />}
            />
          </Route>
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthBootstrap>
  );
}
