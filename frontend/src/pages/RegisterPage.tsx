import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { ApiError } from "../services/api";

const INPUT_CLASS =
  "input input-bordered w-full rounded-xl border-[#d5cebe] bg-[#f5f1e8] text-[#241d18] placeholder:text-[#6b6257] transition-colors focus:border-[#5e642c] focus:bg-[#faf8f3] focus:outline-none";

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [nome, setNome] = useState("");
  const [login, setLogin] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const [isSubmitting, setIsSubmitting] = useState(false);
  const [validationError, setValidationError] = useState<string | null>(null);
  const [conflictError, setConflictError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setValidationError(null);
    setConflictError(null);
    setSuccessMessage(null);

    if (!nome.trim() || !login.trim() || !password || !confirmPassword) {
      setValidationError("Preencha todos os campos obrigatórios.");
      return;
    }

    if (password !== confirmPassword) {
      setValidationError("A confirmação de senha não confere.");
      return;
    }

    setIsSubmitting(true);
    try {
      await register({
        nome: nome.trim(),
        login: login.trim(),
        password,
      });

      setPassword("");
      setConfirmPassword("");
      setSuccessMessage("Cadastro realizado com sucesso!");

      setTimeout(() => {
        navigate("/login", { replace: true });
      }, 1200);
    } catch (err) {
      setPassword("");
      setConfirmPassword("");

      if (err instanceof ApiError && err.status === 409) {
        setConflictError("Este login já está cadastrado.");
      } else if (err instanceof ApiError && err.status === 400) {
        setValidationError(err.message || "Dados inválidos para cadastro.");
      } else {
        setValidationError(
          err instanceof Error ? err.message : "Erro ao realizar cadastro."
        );
      }
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <main className="px-4 py-12">
      <div className="mx-auto max-w-md rounded-3xl border border-[#e2dcce] bg-[#faf8f3] p-7 sm:p-8 text-[#241d18]">
        <div className="mb-6 space-y-1.5">
          <span className="inline-block rounded-full bg-[#dfdec8] px-3 py-0.5 text-[11px] font-semibold uppercase tracking-wider text-[#241d18]">
            BetterCanoas · Novo Perfil
          </span>
          <h1 className="font-editorial text-3xl sm:text-4xl font-normal text-[#241d18]">
            Cadastro
          </h1>
          <p className="text-sm text-[#6b6257]">
            Crie sua conta para colaborar com os bairros de Canoas.
          </p>
        </div>

        {validationError && (
          <div
            role="alert"
            className="mb-4 rounded-2xl border border-[#d97706]/40 bg-[#fef3c7] px-4 py-3 text-sm text-[#78350f]"
          >
            <span className="break-words">{validationError}</span>
          </div>
        )}

        {conflictError && (
          <div
            role="alert"
            className="mb-4 rounded-2xl border border-[#991b1b]/35 bg-[#fee2e2] px-4 py-3 text-sm text-[#7f1d1d]"
          >
            <span className="break-words">{conflictError}</span>
          </div>
        )}

        {successMessage && (
          <div
            role="status"
            className="mb-4 rounded-2xl border border-[#5e642c]/35 bg-[#dfdec8] px-4 py-3 text-sm font-medium text-[#241d18]"
          >
            <span className="break-words">{successMessage}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <div>
            <label
              htmlFor="reg-nome"
              className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
            >
              Nome
            </label>
            <input
              id="reg-nome"
              type="text"
              className={INPUT_CLASS}
              value={nome}
              onChange={(e) => setNome(e.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <div>
            <label
              htmlFor="reg-login"
              className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
            >
              Login
            </label>
            <input
              id="reg-login"
              type="text"
              className={INPUT_CLASS}
              value={login}
              onChange={(e) => setLogin(e.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <div>
            <label
              htmlFor="reg-password"
              className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
            >
              Senha
            </label>
            <input
              id="reg-password"
              type="password"
              className={INPUT_CLASS}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <div>
            <label
              htmlFor="reg-confirm"
              className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
            >
              Confirmar senha
            </label>
            <input
              id="reg-confirm"
              type="password"
              className={INPUT_CLASS}
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <button
            type="submit"
            className="btn w-full mt-2 rounded-full border-none bg-[#5e642c] text-[#faf8f3] hover:bg-[#4c5123]"
            disabled={isSubmitting}
          >
            {isSubmitting ? "Enviando cadastro..." : "Cadastrar"}
          </button>
        </form>

        <p className="text-sm mt-5 text-center text-[#6b6257]">
          Já tem conta?{" "}
          <Link
            to="/login"
            className="font-semibold text-[#5e642c] underline hover:text-[#241d18]"
          >
            Fazer login
          </Link>
        </p>
      </div>
    </main>
  );
}
