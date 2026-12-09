import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import AdminSubNav from "../components/AdminSubNav";
import { adminService } from "../services/adminService";
import type { AdminOverview } from "../types/admin";
import type { CategoriaLixo } from "../types/denuncia";

const CATEGORIA_LABELS: Record<CategoriaLixo, string> = {
  PLASTICO: "Plástico",
  METAL: "Metal",
  ORGANICO: "Orgânico",
  PAPEL: "Papel",
  VIDRO: "Vidro",
  REJEITO: "Rejeito",
  ENTULHO: "Entulho",
  ELETRONICO: "Eletrônico",
  HOSPITALAR: "Hospitalar",
  NAO_IDENTIFICADO: "Não identificado",
};

export default function AdminOverviewPage() {
  const [overview, setOverview] = useState<AdminOverview | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [reloadTick, setReloadTick] = useState(0);

  useEffect(() => {
    let active = true;
    adminService
      .getOverview()
      .then((data) => {
        if (!active) return;
        setOverview(data);
        setErrorMessage(null);
      })
      .catch((err: unknown) => {
        if (!active) return;
        setErrorMessage(
          err instanceof Error
            ? err.message
            : "Não foi possível carregar a visão geral do sistema."
        );
      })
      .finally(() => {
        if (active) setIsLoading(false);
      });

    return () => {
      active = false;
    };
  }, [reloadTick]);

  function handleRetry() {
    setIsLoading(true);
    setErrorMessage(null);
    setReloadTick((t) => t + 1);
  }

  const maxCategoriaTotal = overview?.denuncias.porCategoria.reduce(
    (acc, item) => Math.max(acc, item.total),
    1
  ) ?? 1;

  const hpGlobalPercent =
    overview && overview.inimigos.hpMaxTotal > 0
      ? Math.round(
          (overview.inimigos.hpAtualTotal * 100) / overview.inimigos.hpMaxTotal
        )
      : 0;

  return (
    <main className="mx-auto w-full max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <p className="text-xs font-semibold uppercase tracking-widest text-[#5e642c]">
            Administração
          </p>
          <h1 className="font-editorial mt-1 text-2xl font-bold text-[#241d18] sm:text-3xl">
            Visão Geral do Sistema
          </h1>
          <p className="mt-1 text-sm text-[#5d534a]">
            Acompanhamento consolidado de denúncias, inimigos por bairro e usuários.
          </p>
        </div>

        <AdminSubNav />
      </div>

      {isLoading && (
        <div className="mt-12 flex justify-center">
          <span className="loading loading-spinner loading-lg text-primary" />
        </div>
      )}

      {!isLoading && errorMessage && (
        <div role="alert" className="alert alert-error mt-6">
          <i className="fa-solid fa-circle-exclamation" aria-hidden="true" />
          <span>{errorMessage}</span>
          <button
            type="button"
            onClick={handleRetry}
            className="btn btn-sm btn-ghost"
          >
            Tentar novamente
          </button>
        </div>
      )}

      {!isLoading && !errorMessage && overview && (
        <div className="mt-8 space-y-8">
          {/* KPIs principais */}
          <section aria-label="Indicadores principais" className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <div className="ui-card rounded-2xl border border-[#d6d0c4] bg-[#faf8f3] p-5 shadow-xs">
              <p className="text-xs font-semibold uppercase tracking-wider text-[#6a5f55]">
                Total de Denúncias
              </p>
              <p className="font-editorial mt-2 text-3xl font-bold text-[#241d18]">
                {overview.denuncias.total}
              </p>
              <p className="mt-1 text-xs text-[#5d534a]">
                {overview.denuncias.validadas} pendentes · {overview.denuncias.limpas} limpas
              </p>
            </div>

            <div className="ui-card rounded-2xl border border-[#d6d0c4] bg-[#faf8f3] p-5 shadow-xs">
              <p className="text-xs font-semibold uppercase tracking-wider text-[#6a5f55]">
                Taxa de Limpeza
              </p>
              <p className="font-editorial mt-2 text-3xl font-bold text-[#5e642c]">
                {overview.denuncias.taxaLimpeza.toFixed(1)}%
              </p>
              <div className="mt-2 h-2 w-full overflow-hidden rounded-full bg-[#e6dfd2]">
                <div
                  className="h-full rounded-full bg-[#5e642c] transition-all"
                  style={{ width: `${Math.min(100, overview.denuncias.taxaLimpeza)}%` }}
                />
              </div>
            </div>

            <div className="ui-card rounded-2xl border border-[#d6d0c4] bg-[#faf8f3] p-5 shadow-xs">
              <p className="text-xs font-semibold uppercase tracking-wider text-[#6a5f55]">
                Inimigos Ativos
              </p>
              <p className="font-editorial mt-2 text-3xl font-bold text-[#241d18]">
                {overview.inimigos.ativos}{" "}
                <span className="text-base font-normal text-[#6a5f55]">
                  / {overview.inimigos.total}
                </span>
              </p>
              <p className="mt-1 text-xs text-[#5d534a]">
                {overview.inimigos.derrotados} derrotados
              </p>
            </div>

            <div className="ui-card rounded-2xl border border-[#d6d0c4] bg-[#faf8f3] p-5 shadow-xs">
              <p className="text-xs font-semibold uppercase tracking-wider text-[#6a5f55]">
                Usuários Cadastrados
              </p>
              <p className="font-editorial mt-2 text-3xl font-bold text-[#241d18]">
                {overview.usuarios.total}
              </p>
              <p className="mt-1 text-xs text-[#5d534a]">
                {overview.usuarios.inspetores} inspetores · {overview.usuarios.administradores} admins
              </p>
            </div>
          </section>

          {/* Bloco 1: Denúncias */}
          <section className="ui-panel rounded-3xl border border-[#d6d0c4] bg-[#faf8f3] p-6 shadow-xs">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 className="font-editorial text-xl font-bold text-[#241d18]">
                Denúncias
              </h2>
              <div className="flex flex-wrap gap-2 text-xs">
                <span className="badge badge-warning text-amber-950">
                  Validadas: {overview.denuncias.validadas}
                </span>
                <span className="badge badge-success text-green-950">
                  Limpas: {overview.denuncias.limpas}
                </span>
                <span className="badge badge-error text-white">
                  Rejeitadas IA: {overview.denuncias.rejeitadasIa}
                </span>
              </div>
            </div>

            <div className="mt-6 grid gap-6 lg:grid-cols-2">
              {/* Distribuição por categoria */}
              <div>
                <h3 className="text-sm font-semibold text-[#4a423a]">
                  Distribuição por Categoria
                </h3>
                {overview.denuncias.porCategoria.length === 0 ? (
                  <p className="mt-3 text-sm text-[#6a5f55]">
                    Nenhuma denúncia categorizada registrada ainda.
                  </p>
                ) : (
                  <ul className="mt-3 space-y-2.5">
                    {overview.denuncias.porCategoria.map((item) => {
                      const pct = Math.round((item.total * 100) / maxCategoriaTotal);
                      return (
                        <li key={item.categoria} className="space-y-1">
                          <div className="flex justify-between text-xs font-medium text-[#241d18]">
                            <span>{CATEGORIA_LABELS[item.categoria] ?? item.categoria}</span>
                            <span>{item.total}</span>
                          </div>
                          <div className="h-2 w-full overflow-hidden rounded-full bg-[#e6dfd2]">
                            <div
                              className="h-full rounded-full bg-[#5e642c]"
                              style={{ width: `${pct}%` }}
                            />
                          </div>
                        </li>
                      );
                    })}
                  </ul>
                )}
              </div>

              {/* Top 5 bairros com denúncias pendentes */}
              <div>
                <h3 className="text-sm font-semibold text-[#4a423a]">
                  Top 5 Bairros com Denúncias Pendentes
                </h3>
                {overview.denuncias.topBairrosPendentes.length === 0 ? (
                  <p className="mt-3 text-sm text-[#6a5f55]">
                    Nenhum bairro com denúncias pendentes no momento.
                  </p>
                ) : (
                  <div className="mt-3 overflow-x-auto rounded-2xl border border-[#e3ddd1] bg-white">
                    <table className="table table-sm">
                      <thead>
                        <tr className="text-[#5d534a]">
                          <th>Bairro</th>
                          <th className="text-right">Pendentes</th>
                        </tr>
                      </thead>
                      <tbody>
                        {overview.denuncias.topBairrosPendentes.map((bairro) => (
                          <tr key={bairro.bairroId}>
                            <td className="font-medium text-[#241d18]">
                              {bairro.bairroNome}
                            </td>
                            <td className="text-right font-semibold text-amber-800">
                              {bairro.pendentes}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          </section>

          {/* Bloco 2: Inimigos / Bairros */}
          <section className="ui-panel rounded-3xl border border-[#d6d0c4] bg-[#faf8f3] p-6 shadow-xs">
            <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <h2 className="font-editorial text-xl font-bold text-[#241d18]">
                  Inimigos &amp; Bairros
                </h2>
                <p className="text-xs text-[#5d534a]">
                  HP global restante: {overview.inimigos.hpAtualTotal} /{" "}
                  {overview.inimigos.hpMaxTotal} ({hpGlobalPercent}%)
                </p>
              </div>
              <div className="w-full sm:w-64">
                <div className="h-2.5 w-full overflow-hidden rounded-full bg-[#e6dfd2]">
                  <div
                    className="h-full rounded-full bg-amber-600"
                    style={{ width: `${Math.min(100, hpGlobalPercent)}%` }}
                  />
                </div>
              </div>
            </div>

            <div className="mt-5 overflow-x-auto rounded-2xl border border-[#e3ddd1] bg-white">
              <table className="table table-sm">
                <thead>
                  <tr className="text-[#5d534a]">
                    <th>Bairro</th>
                    <th>Inimigo</th>
                    <th>Status</th>
                    <th className="w-48">HP</th>
                  </tr>
                </thead>
                <tbody>
                  {overview.inimigos.bairrosCriticos.map((item, index) => {
                    const pct =
                      item.hpMax > 0
                        ? Math.round((item.hpAtual * 100) / item.hpMax)
                        : 0;
                    return (
                      <tr key={item.bairroId ?? `${item.bairroNome}-${index}`}>
                        <td className="font-medium text-[#241d18]">
                          {item.bairroNome}
                        </td>
                        <td className="text-[#4a423a]">{item.inimigoNome}</td>
                        <td>
                          <span
                            className={`badge badge-sm ${
                              item.status === "DERROTADO"
                                ? "badge-success text-green-950"
                                : "badge-warning text-amber-950"
                            }`}
                          >
                            {item.status === "DERROTADO" ? "Derrotado" : "Ativo"}
                          </span>
                        </td>
                        <td>
                          <div className="flex items-center gap-2">
                            <div className="h-2 flex-1 overflow-hidden rounded-full bg-[#e6dfd2]">
                              <div
                                className={`h-full rounded-full ${
                                  item.status === "DERROTADO"
                                    ? "bg-emerald-600"
                                    : "bg-amber-600"
                                }`}
                                style={{ width: `${Math.min(100, pct)}%` }}
                              />
                            </div>
                            <span className="w-20 text-right text-xs text-[#5d534a]">
                              {item.hpAtual}/{item.hpMax}
                            </span>
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </section>

          {/* Bloco 3: Usuários */}
          <section className="ui-panel rounded-3xl border border-[#d6d0c4] bg-[#faf8f3] p-6 shadow-xs">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <h2 className="font-editorial text-xl font-bold text-[#241d18]">
                  Usuários
                </h2>
                <p className="text-xs text-[#5d534a]">
                  Jogadores: {overview.usuarios.jogadores} · Inspetores:{" "}
                  {overview.usuarios.inspetores} · Administradores:{" "}
                  {overview.usuarios.administradores}
                </p>
              </div>
              <Link
                to="/admin/usuarios"
                className="btn btn-sm bg-[#5e642c] text-white hover:bg-[#4b5022] border-none"
              >
                <i className="fa-solid fa-user-shield mr-1.5" aria-hidden="true" />
                Gerenciar Inspetores
              </Link>
            </div>

            <div className="mt-5 overflow-x-auto rounded-2xl border border-[#e3ddd1] bg-white">
              <table className="table table-sm">
                <thead>
                  <tr className="text-[#5d534a]">
                    <th>#</th>
                    <th>Nome</th>
                    <th>Login</th>
                    <th className="text-right">XP</th>
                  </tr>
                </thead>
                <tbody>
                  {overview.usuarios.topPorXp.map((user, idx) => (
                    <tr key={user.id}>
                      <td className="font-semibold text-[#5e642c]">{idx + 1}</td>
                      <td className="font-medium text-[#241d18]">
                        {user.nome || "Sem nome"}
                      </td>
                      <td className="text-[#5d534a]">{user.login}</td>
                      <td className="text-right font-semibold text-[#241d18]">
                        {user.xp} XP
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        </div>
      )}
    </main>
  );
}
