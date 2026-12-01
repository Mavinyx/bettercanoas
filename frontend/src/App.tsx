import { Navigate, Route, Routes } from "react-router-dom";
import Home from "./pages/Home";
import Guias from "./pages/Guias";
import ColetaDomiciliar from "./pages/ColetaDomiciliar";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import DenunciasPage from "./pages/DenunciasPage";
import Header from "./components/Header";
import { AuthProvider } from "./context/AuthContext";
import { ProtectedRoute } from "./components/ProtectedRoute";

function AppContent() {
  return (
    <>
      <Header />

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
      </Routes>
    </>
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