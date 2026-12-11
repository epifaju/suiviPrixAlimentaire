import { Navigate, Route, Routes } from 'react-router-dom';
import { AuthBootstrap } from '@/components/layout/ProtectedRoute';
import { AdminLayoutStep10 } from '@/components/layout/AdminLayoutStep10';
import { ProtectedRoute } from '@/components/layout/ProtectedRoute';
import { HomePage } from '@/pages/HomePage';
import { ProductSearchPage } from '@/pages/ProductSearchPage';
import { PriceComparisonPage } from '@/pages/PriceComparisonPage';
import { PriceHistoryPage } from '@/pages/PriceHistoryPage';
import { MarketDetailPage } from '@/pages/MarketDetailPage';
import { BasketPage } from '@/pages/BasketPage';
import { ForbiddenPage } from '@/pages/ForbiddenPage';
import { LoginPage } from '@/pages/auth/LoginPage';
import { SignupPage } from '@/pages/auth/SignupPage';
import { ProfilePage } from '@/pages/auth/ProfilePage';
import { AlertsPage } from '@/pages/auth/AlertsPage';
import { CollectorEntryPageStep11 } from '@/pages/collector/CollectorEntryPageStep11';
import { DashboardPageStep10 } from '@/pages/admin/DashboardPageStep10';
import { ValidationPage } from '@/pages/admin/ValidationPage';
import { ProductsAdminPage } from '@/pages/admin/ProductsAdminPage';
import { MarketsAdminPage } from '@/pages/admin/MarketsAdminPage';
import { UsersAdminPage } from '@/pages/admin/UsersAdminPage';
import { AssignmentsAdminPage } from '@/pages/admin/AssignmentsAdminPage';
import { ExportPage } from '@/pages/admin/ExportPage';
import { AuditPage } from '@/pages/admin/AuditPage';
import { RulesAdminPage } from '@/pages/admin/RulesAdminPage';
import { StockShortagesAdminPage } from '@/pages/admin/StockShortagesAdminPage';
import { ContributePage } from '@/pages/ContributePage';
import { InstitutionalInsightsPage } from '@/pages/InstitutionalInsightsPage';

export default function Step10App() {
  return (
    <AuthBootstrap>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/produits" element={<ProductSearchPage />} />
        <Route path="/prix/:productId" element={<PriceComparisonPage />} />
        <Route path="/historique/:productId/:marketId" element={<PriceHistoryPage />} />
        <Route path="/marche/:marketId" element={<MarketDetailPage />} />
        <Route path="/panier" element={<BasketPage />} />
        <Route path="/observatoire" element={<InstitutionalInsightsPage />} />
        <Route path="/contribuer" element={<ContributePage />} />
        <Route path="/connexion" element={<LoginPage />} />
        <Route path="/inscription" element={<SignupPage />} />
        <Route path="/403" element={<ForbiddenPage />} />

        <Route element={<ProtectedRoute minRole="USER" />}>
          <Route path="/profil" element={<ProfilePage />} />
          <Route path="/alertes" element={<AlertsPage />} />
        </Route>

        <Route element={<ProtectedRoute minRole="COLLECTOR" />}>
          <Route element={<AdminLayoutStep10 />}>
            <Route path="/collecteur/saisie" element={<CollectorEntryPageStep11 />} />
            <Route path="/collecteur" element={<Navigate to="/collecteur/saisie" replace />} />
          </Route>
        </Route>

        <Route element={<ProtectedRoute minRole="VALIDATOR" />}>
          <Route element={<AdminLayoutStep10 />}>
            <Route path="/admin/validations" element={<ValidationPage />} />
            <Route path="/admin/ruptures" element={<StockShortagesAdminPage />} />
          </Route>
        </Route>

        <Route element={<ProtectedRoute minRole="ANALYST" />}>
          <Route element={<AdminLayoutStep10 />}>
            <Route path="/admin/dashboard" element={<DashboardPageStep10 />} />
            <Route path="/admin/export" element={<ExportPage />} />
          </Route>
        </Route>

        <Route element={<ProtectedRoute minRole="ADMIN" />}>
          <Route element={<AdminLayoutStep10 />}>
            <Route path="/admin" element={<Navigate to="/admin/dashboard" replace />} />
            <Route path="/admin/produits" element={<ProductsAdminPage />} />
            <Route path="/admin/marches" element={<MarketsAdminPage />} />
            <Route path="/admin/utilisateurs" element={<UsersAdminPage />} />
            <Route path="/admin/assignations" element={<AssignmentsAdminPage />} />
            <Route path="/admin/regles" element={<RulesAdminPage />} />
            <Route path="/admin/audit" element={<AuditPage />} />
          </Route>
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthBootstrap>
  );
}
