import { Navigate, Route, Routes } from "react-router-dom";
import Home from "./pages/Home";
import Guias from "./pages/Guias";
import ColetaDomiciliar from "./pages/ColetaDomiciliar";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import DenunciasPage from "./pages/DenunciasPage";
import InspectorPage from "./pages/InspectorPage";
import AdminOverviewPage from "./pages/AdminOverviewPage";
import AdminUsersPage from "./pages/AdminUsersPage";
import NotFoundPage from "./pages/NotFoundPage";
import Header from "./components/Header";
import Footer from "./components/Footer";
import { AuthProvider } from "./context/AuthContext";
import { ProtectedRoute } from "./components/ProtectedRoute";

function AppContent() {
  return (
    <div className="site-shell">
      <Header />

      <div className="site-main">
        <Routes>
          {/* Rotas públicas */}
          <Route path="/" element={<Home />} />
          <Route path="/guias" element={<Guias />} />
          <Route path="/coleta-domicialiar" element={<ColetaDomiciliar />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/registro" element={<RegisterPage />} />
          <Route path="/cadastro" element={<RegisterPage />} />

          {/* Rota unificada de denúncias e mapa de bosses */}
          <Route
            path="/denuncia"
            element={
              <ProtectedRoute>
                <DenunciasPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/denuncias/nova"
            element={<Navigate to="/denuncia" replace />}
          />
          <Route
            path="/denuncias/historico"
            element={<Navigate to="/denuncia?aba=historico" replace />}
          />

          {/* Painel do Inspetor */}
          <Route
            path="/inspetor"
            element={
              <ProtectedRoute allowedRoles={["ROLE_INSPECTOR", "ROLE_ADMIN"]}>
                <InspectorPage />
              </ProtectedRoute>
            }
          />

          {/* Painel do Administrador (retorna 404 se não autorizado) */}
          <Route
            path="/admin"
            element={
              <ProtectedRoute allowedRoles={["ROLE_ADMIN"]} notFoundOnUnauthorized>
                <AdminOverviewPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/usuarios"
            element={
              <ProtectedRoute allowedRoles={["ROLE_ADMIN"]} notFoundOnUnauthorized>
                <AdminUsersPage />
              </ProtectedRoute>
            }
          />

          {/* Rota 404 */}
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </div>

      <Footer />
    </div>
  );
}

function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}

export default App;