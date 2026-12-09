import { useEffect, useRef, useState } from "react";
import { Link, NavLink, useLocation, useNavigate } from "react-router-dom";
import logo from "../assets/logo.png";
import { useAuth } from "../context/AuthContext";
import LixeiraIcon, { type CorLixeira } from "./LixeiraIcon";

interface NavItemConfig {
  to: string;
  label: string;
  cor: CorLixeira;
  end?: boolean;
}

const PUBLIC_NAV_ITEMS: NavItemConfig[] = [
  { to: "/", label: "Home", cor: "verde", end: true },
  { to: "/guias", label: "Guias", cor: "azul" },
  { to: "/coleta-domicialiar", label: "Coleta", cor: "marrom" },
];

function getInitials(nome?: string, login?: string): string {
  const source = (nome || login || "U").trim();
  const parts = source.split(/\s+/);
  if (parts.length >= 2) {
    return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
  }
  return source.slice(0, 2).toUpperCase();
}

export default function Header() {
  const { isAuthenticated, user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [menuOpen, setMenuOpen] = useState(false);
  const headerRef = useRef<HTMLElement | null>(null);

  // Fecha o menu mobile ao clicar fora ou pressionar Escape
  useEffect(() => {
    if (!menuOpen) return;

    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setMenuOpen(false);
      }
    }

    function handleClickOutside(event: MouseEvent) {
      if (
        headerRef.current &&
        !headerRef.current.contains(event.target as Node)
      ) {
        setMenuOpen(false);
      }
    }

    document.addEventListener("keydown", handleKeyDown);
    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("keydown", handleKeyDown);
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, [menuOpen]);

  const currentPath = location.pathname;
  const [lastPath, setLastPath] = useState(currentPath);
  if (currentPath !== lastPath) {
    setLastPath(currentPath);
    if (menuOpen) {
      setMenuOpen(false);
    }
  }

  async function handleLogout() {
    setMenuOpen(false);
    await logout();
    navigate("/login", { replace: true });
  }

  const displayName = user?.nome?.trim() || user?.login || "Usuário";
  const initials = getInitials(user?.nome, user?.login);
  const userXp = user?.xp ?? 0;
  const isInspector = Boolean(
    user?.papel?.some(
      (role) => role === "ROLE_INSPECTOR" || role === "ROLE_ADMIN"
    )
  );
  const isAdmin = Boolean(
    user?.papel?.some((role) => role === "ROLE_ADMIN")
  );

  return (
    <header ref={headerRef} id="cabeçalho" className="site-header">
      <div className="site-header__inner">
        {/* Esquerda: Links principais com lixeiras grandes */}
        <nav
          id="site-primary-nav"
          aria-label="Navegação principal"
          className={`site-nav ${menuOpen ? "site-nav--open" : ""}`}
        >
          <div className="site-nav__links">
            {PUBLIC_NAV_ITEMS.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                onClick={() => setMenuOpen(false)}
                className={({ isActive }) =>
                  `site-nav__link ${isActive ? "site-nav__link--active" : ""}`
                }
              >
                <LixeiraIcon cor={item.cor} />
                <span>{item.label}</span>
              </NavLink>
            ))}

            <NavLink
              to="/denuncia"
              onClick={() => setMenuOpen(false)}
              className={({ isActive }) =>
                `site-nav__link ${isActive ? "site-nav__link--active" : ""}`
              }
            >
              <LixeiraIcon cor="amarelo" />
              <span>Denúncia</span>
            </NavLink>

            {isAuthenticated && isInspector && (
              <NavLink
                to="/inspetor"
                onClick={() => setMenuOpen(false)}
                className={({ isActive }) =>
                  `site-nav__link ${isActive ? "site-nav__link--active" : ""}`
                }
              >
                <LixeiraIcon cor="roxo" />
                <span>Inspetor</span>
              </NavLink>
            )}

            {isAuthenticated && isAdmin && (
              <NavLink
                to="/admin"
                onClick={() => setMenuOpen(false)}
                className={({ isActive }) =>
                  `site-nav__link ${isActive ? "site-nav__link--active" : ""}`
                }
              >
                <LixeiraIcon cor="cinza" />
                <span>Admin</span>
              </NavLink>
            )}

            {/* Área de conta dentro do dropdown apenas no mobile */}
            <div className="site-nav__mobile-account">
              {isAuthenticated ? (
                <>
                  <Link
                    to="/denuncia"
                    onClick={() => setMenuOpen(false)}
                    className="site-user-pill"
                  >
                    <span className="site-user-avatar" aria-hidden="true">
                      {initials}
                    </span>
                    <span className="site-user-name">{displayName}</span>
                    <span className="site-user-xp" aria-label={`${userXp} pontos de experiência`}>
                      <i className="fa-solid fa-star" aria-hidden="true" />
                      <span>{userXp} XP</span>
                    </span>
                  </Link>
                  <button
                    type="button"
                    onClick={handleLogout}
                    className="site-logout-btn"
                  >
                    <i className="fa-solid fa-right-from-bracket" aria-hidden="true" />
                    <span>Sair</span>
                  </button>
                </>
              ) : (
                <NavLink
                  to="/login"
                  onClick={() => setMenuOpen(false)}
                  className={({ isActive }) =>
                    `site-login-btn ${isActive ? "site-login-btn--active" : ""}`
                  }
                >
                  <span className="site-user-avatar site-user-avatar--guest" aria-hidden="true">
                    <i className="fa-solid fa-user" />
                  </span>
                  <span>Entrar</span>
                </NavLink>
              )}
            </div>
          </div>
        </nav>

        {/* Centro: Título e Logo do site */}
        <Link
          to="/"
          className="site-brand"
          onClick={() => setMenuOpen(false)}
        >
          <img src={logo} alt="Logo Better Canoas" />
          
        </Link>

        {/* Direita: Usuário (foto/avatar + nome + sair) ou Login */}
        <div className="site-header__right">
          <div className="site-account">
            {isAuthenticated ? (
              <>
                <Link
                  to="/denuncia"
                  className="site-user-pill"
                  title={`${displayName} (${userXp} XP) — ir para Denúncias`}
                >
                  <span className="site-user-avatar" aria-hidden="true">
                    {initials}
                  </span>
                  <span className="site-user-name">{displayName}</span>
                  <span className="site-user-xp" aria-label={`${userXp} pontos de experiência`}>
                    <i className="fa-solid fa-star" aria-hidden="true" />
                    <span>{userXp} XP</span>
                  </span>
                </Link>
                <button
                  type="button"
                  onClick={handleLogout}
                  className="site-logout-btn"
                  title="Sair da conta"
                >
                  <i className="fa-solid fa-right-from-bracket" aria-hidden="true" />
                  <span>Sair</span>
                </button>
              </>
            ) : (
              <NavLink
                to="/login"
                className={({ isActive }) =>
                  `site-login-btn ${isActive ? "site-login-btn--active" : ""}`
                }
              >
                <span className="site-user-avatar site-user-avatar--guest" aria-hidden="true">
                  <i className="fa-solid fa-user" />
                </span>
                <span>Login</span>
              </NavLink>
            )}
          </div>

          <button
            type="button"
            className="site-header__toggle"
            aria-label={
              menuOpen ? "Fechar menu de navegação" : "Abrir menu de navegação"
            }
            aria-expanded={menuOpen}
            aria-controls="site-primary-nav"
            onClick={() => setMenuOpen((prev) => !prev)}
          >
            <i className={menuOpen ? "fa-solid fa-xmark" : "fa-solid fa-bars"} />
          </button>
        </div>
      </div>
    </header>
  );
}
