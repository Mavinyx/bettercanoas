import { useState, type FormEvent } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { ApiError } from "../services/api";

interface LocationState {
  from?: { pathname?: string };
}

const INPUT_CLASS =
  "input input-bordered w-full rounded-xl border-[#d5cebe] bg-[#f5f1e8] text-[#241d18] placeholder:text-[#6b6257] transition-colors focus:border-[#5e642c] focus:bg-[#faf8f3] focus:outline-none";

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [loginInput, setLoginInput] = useState("");
  const [password, setPassword] = useState("");

  const [isSubmitting, setIsSubmitting] = useState(false);
  const [validationError, setValidationError] = useState<string | null>(null);
  const [credentialsError, setCredentialsError] = useState<string | null>(null);

  const destino =
    (location.state as LocationState | null)?.from?.pathname || "/denuncia";

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setValidationError(null);
    setCredentialsError(null);

    if (!loginInput.trim() || !password) {
      setValidationError("Informe login e senha.");
      return;
    }

    setIsSubmitting(true);
    try {
      await login({ login: loginInput.trim(), password });
      setPassword("");
      navigate(destino, { replace: true });
    } catch (err) {
      setPassword("");
      if (
        err instanceof ApiError &&
        (err.status === 401 || err.status === 403 || err.status === 400)
      ) {
        setCredentialsError("Login ou senha inválidos.");
      } else {
        setCredentialsError(
          err instanceof Error ? err.message : "Erro ao autenticar."
        );
      }
    } finally {
      setIsSubmitting(false);
    }
  }

  const redirectedFromDenuncia =
    (location.state as LocationState | null)?.from?.pathname === "/denuncia";

  return (
    <main className="px-4 py-12">
      <div className="mx-auto max-w-md rounded-3xl border border-[#e2dcce] bg-[#faf8f3] p-7 sm:p-8 text-[#241d18]">
        <div className="mb-6 space-y-1.5">
          <h1 className="font-editorial text-3xl sm:text-4xl font-normal text-[#241d18]">
            Entrar
          </h1>
          <p className="text-sm text-[#6b6257]">
            Acesse sua conta para registrar denúncias e acompanhar seu XP.
          </p>
        </div>

        {redirectedFromDenuncia && (
          <div
            role="status"
            className="mb-4 rounded-2xl border border-[#5e642c]/35 bg-[#eef2e2] px-4 py-3 text-sm text-[#241d18]"
          >
            Faça login para acessar a área de Denúncias e registrar uma ocorrência.
          </div>
        )}

        {validationError && (
          <div
            role="alert"
            className="mb-4 rounded-2xl border border-[#d97706]/40 bg-[#fef3c7] px-4 py-3 text-sm text-[#78350f]"
          >
            <span className="break-words">{validationError}</span>
          </div>
        )}

        {credentialsError && (
          <div
            role="alert"
            className="mb-4 rounded-2xl border border-[#991b1b]/35 bg-[#fee2e2] px-4 py-3 text-sm text-[#7f1d1d]"
          >
            <span className="break-words">{credentialsError}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <div>
            <label
              htmlFor="login-input"
              className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
            >
              Login
            </label>
            <input
              id="login-input"
              type="text"
              className={INPUT_CLASS}
              value={loginInput}
              onChange={(e) => setLoginInput(e.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <div>
            <label
              htmlFor="login-password"
              className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
            >
              Senha
            </label>
            <input
              id="login-password"
              type="password"
              className={INPUT_CLASS}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <button
            type="submit"
            className="btn w-full mt-2 rounded-full border-none bg-[#5e642c] text-[#faf8f3] hover:bg-[#4c5123]"
            disabled={isSubmitting}
          >
            {isSubmitting ? "Entrando..." : "Entrar"}
          </button>
        </form>

        <p className="text-sm mt-5 text-center text-[#6b6257]">
          Ainda não tem conta?{" "}
          <Link
            to="/cadastro"
            className="font-semibold text-[#5e642c] underline hover:text-[#241d18]"
          >
            Criar conta
          </Link>
        </p>
      </div>
    </main>
  );
}
