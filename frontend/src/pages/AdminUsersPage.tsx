import { useEffect, useState } from "react";
import AdminSubNav from "../components/AdminSubNav";
import { adminService } from "../services/adminService";
import type {
  AdminUser,
  AssignableUserRole,
  UserRoleFilter,
} from "../types/admin";
import type { PageResponse } from "../types/inspector";

const ROLE_LABELS: Record<string, string> = {
  ROLE_ADMIN: "Admin",
  ROLE_INSPECTOR: "Inspetor",
  ROLE_PLAYER: "Jogador",
};

interface PendingRoleChange {
  user: AdminUser;
  nextRole: AssignableUserRole;
}

export default function AdminUsersPage() {
  const [searchInput, setSearchInput] = useState("");
  const [appliedSearch, setAppliedSearch] = useState("");
  const [roleFilter, setRoleFilter] = useState<UserRoleFilter>("");
  const [page, setPage] = useState(0);

  const [usersPage, setUsersPage] = useState<PageResponse<AdminUser> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);

  const [pendingChange, setPendingChange] = useState<PendingRoleChange | null>(null);
  const [isSaving, setIsSaving] = useState(false);
  const [reloadTick, setReloadTick] = useState(0);

  useEffect(() => {
    let active = true;
    adminService
      .getUsers({
        search: appliedSearch,
        role: roleFilter,
        page,
        size: 15,
      })
      .then((result) => {
        if (!active) return;
        setUsersPage(result);
        setErrorMessage(null);
      })
      .catch((err: unknown) => {
        if (!active) return;
        setErrorMessage(
          err instanceof Error
            ? err.message
            : "Não foi possível carregar a lista de usuários."
        );
      })
      .finally(() => {
        if (active) setIsLoading(false);
      });

    return () => {
      active = false;
    };
  }, [appliedSearch, roleFilter, page, reloadTick]);

  function handleSearchSubmit(event: React.FormEvent) {
    event.preventDefault();
    setIsLoading(true);
    setPage(0);
    setAppliedSearch(searchInput);
  }

  function handleRoleFilterChange(nextRole: UserRoleFilter) {
    setIsLoading(true);
    setPage(0);
    setRoleFilter(nextRole);
  }

  async function handleConfirmRoleChange() {
    if (!pendingChange) return;
    setIsSaving(true);
    setErrorMessage(null);
    setFeedbackMessage(null);

    try {
      const updated = await adminService.updateUserRole(
        pendingChange.user.id,
        pendingChange.nextRole
      );
      if (roleFilter) {
        setIsLoading(true);
        setReloadTick((t) => t + 1);
      } else {
        setUsersPage((prev) => {
          if (!prev) return prev;
          return {
            ...prev,
            content: prev.content.map((item) =>
              item.id === updated.id ? updated : item
            ),
          };
        });
      }
      const label =
        pendingChange.nextRole === "INSPECTOR"
          ? "promovido a Inspetor"
          : "rebaixado para Jogador";
      setFeedbackMessage(
        `${updated.nome || updated.login} foi ${label} com sucesso.`
      );
      setPendingChange(null);
    } catch (err) {
      setErrorMessage(
        err instanceof Error
          ? err.message
          : "Não foi possível atualizar o papel do usuário."
      );
      setPendingChange(null);
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <main className="mx-auto w-full max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <p className="text-xs font-semibold uppercase tracking-widest text-[#5e642c]">
            Administração
          </p>
          <h1 className="font-editorial mt-1 text-2xl font-bold text-[#241d18] sm:text-3xl">
            Usuários &amp; Inspetores
          </h1>
          <p className="mt-1 text-sm text-[#5d534a]">
            Promova jogadores a inspetores ou gerencie acessos de fiscalização.
          </p>
        </div>

        <AdminSubNav />
      </div>

      {/* Filtros */}
      <section className="ui-panel mt-6 rounded-3xl border border-[#d6d0c4] bg-[#faf8f3] p-5 shadow-xs">
        <form
          onSubmit={handleSearchSubmit}
          className="flex flex-col gap-3 sm:flex-row sm:items-end"
        >
          <div className="flex-1">
            <label
              htmlFor="admin-user-search"
              className="mb-1 block text-xs font-semibold uppercase tracking-wider text-[#5d534a]"
            >
              Buscar por nome ou login
            </label>
            <input
              id="admin-user-search"
              type="text"
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              placeholder="Ex.: maria ou maria@canoas.rs.gov.br"
              className="input input-bordered w-full bg-white text-[#241d18]"
            />
          </div>

          <div className="w-full sm:w-52">
            <label
              htmlFor="admin-user-role-filter"
              className="mb-1 block text-xs font-semibold uppercase tracking-wider text-[#5d534a]"
            >
              Papel
            </label>
            <select
              id="admin-user-role-filter"
              value={roleFilter}
              onChange={(e) =>
                handleRoleFilterChange(e.target.value as UserRoleFilter)
              }
              className="select select-bordered w-full bg-white text-[#241d18]"
            >
              <option value="">Todos</option>
              <option value="PLAYER">Jogador</option>
              <option value="INSPECTOR">Inspetor</option>
              <option value="ADMIN">Admin</option>
            </select>
          </div>

          <button
            type="submit"
            className="btn bg-[#5e642c] text-white hover:bg-[#4b5022] border-none"
          >
            <i className="fa-solid fa-magnifying-glass mr-1.5" aria-hidden="true" />
            Buscar
          </button>
        </form>
      </section>

      {feedbackMessage && (
        <div role="status" className="alert alert-success mt-5">
          <i className="fa-solid fa-circle-check" aria-hidden="true" />
          <span>{feedbackMessage}</span>
        </div>
      )}

      {errorMessage && (
        <div role="alert" className="alert alert-error mt-5">
          <i className="fa-solid fa-circle-exclamation" aria-hidden="true" />
          <span>{errorMessage}</span>
        </div>
      )}

      {/* Tabela de usuários */}
      <section className="mt-6 overflow-hidden rounded-3xl border border-[#d6d0c4] bg-white shadow-xs">
        {isLoading ? (
          <div className="flex justify-center py-12">
            <span className="loading loading-spinner loading-lg text-primary" />
          </div>
        ) : !usersPage || usersPage.content.length === 0 ? (
          <div className="px-6 py-12 text-center text-sm text-[#5d534a]">
            Nenhum usuário encontrado com os filtros selecionados.
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="table">
                <thead>
                  <tr className="bg-[#faf8f3] text-[#4a423a]">
                    <th>Nome</th>
                    <th>Login</th>
                    <th className="text-right">XP</th>
                    <th>Papel</th>
                    <th className="text-right">Ação</th>
                  </tr>
                </thead>
                <tbody>
                  {usersPage.content.map((item) => (
                    <tr key={item.id} className="hover:bg-[#faf8f3]/70">
                      <td className="font-medium text-[#241d18]">
                        {item.nome || "Sem nome"}
                      </td>
                      <td className="text-[#5d534a]">{item.login}</td>
                      <td className="text-right font-semibold text-[#241d18]">
                        {item.xp}
                      </td>
                      <td>
                        <div className="flex flex-wrap gap-1">
                          {item.papeis.map((role) => (
                            <span
                              key={role}
                              className={`badge badge-sm ${
                                role === "ROLE_ADMIN"
                                  ? "badge-neutral"
                                  : role === "ROLE_INSPECTOR"
                                    ? "badge-secondary"
                                    : "badge-ghost"
                              }`}
                            >
                              {ROLE_LABELS[role] ?? role}
                            </span>
                          ))}
                        </div>
                      </td>
                      <td className="text-right">
                        {item.admin ? (
                          <span className="text-xs font-medium text-[#7b7065]">
                            Protegido (Admin)
                          </span>
                        ) : item.inspetor ? (
                          <button
                            type="button"
                            onClick={() =>
                              setPendingChange({ user: item, nextRole: "PLAYER" })
                            }
                            className="btn btn-xs btn-outline border-amber-700 text-amber-800 hover:bg-amber-700 hover:text-white"
                          >
                            Rebaixar para Jogador
                          </button>
                        ) : (
                          <button
                            type="button"
                            onClick={() =>
                              setPendingChange({ user: item, nextRole: "INSPECTOR" })
                            }
                            className="btn btn-xs bg-[#5e642c] text-white hover:bg-[#4b5022] border-none"
                          >
                            Promover a Inspetor
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {usersPage.totalPages > 1 && (
              <div className="flex items-center justify-between border-t border-[#e6dfd2] bg-[#faf8f3] px-4 py-3 text-sm text-[#4a423a]">
                <span>
                  Página {usersPage.number + 1} de {usersPage.totalPages} (
                  {usersPage.totalElements} usuários)
                </span>
                <div className="flex gap-2">
                  <button
                    type="button"
                    disabled={page === 0}
                    onClick={() => setPage((p) => Math.max(0, p - 1))}
                    className="btn btn-xs btn-outline"
                  >
                    Anterior
                  </button>
                  <button
                    type="button"
                    disabled={page + 1 >= usersPage.totalPages}
                    onClick={() => setPage((p) => p + 1)}
                    className="btn btn-xs btn-outline"
                  >
                    Próxima
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </section>

      {/* Modal de confirmação */}
      {pendingChange && (
        <div
          role="dialog"
          aria-modal="true"
          aria-labelledby="confirm-role-title"
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4"
        >
          <div className="w-full max-w-md rounded-3xl border border-[#d6d0c4] bg-[#faf8f3] p-6 shadow-xl">
            <h2
              id="confirm-role-title"
              className="font-editorial text-xl font-bold text-[#241d18]"
            >
              Confirmar alteração de papel
            </h2>
            <p className="mt-3 text-sm leading-relaxed text-[#4a423a]">
              Você tem certeza que deseja{" "}
              <strong>
                {pendingChange.nextRole === "INSPECTOR"
                  ? "promover a Inspetor"
                  : "rebaixar para Jogador"}
              </strong>{" "}
              o usuário{" "}
              <strong>
                {pendingChange.user.nome || pendingChange.user.login}
              </strong>{" "}
              ({pendingChange.user.login})?
            </p>

            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                disabled={isSaving}
                onClick={() => setPendingChange(null)}
                className="btn btn-sm btn-ghost"
              >
                Cancelar
              </button>
              <button
                type="button"
                disabled={isSaving}
                onClick={() => void handleConfirmRoleChange()}
                className="btn btn-sm bg-[#5e642c] text-white hover:bg-[#4b5022] border-none"
              >
                {isSaving ? (
                  <span className="loading loading-spinner loading-xs" />
                ) : (
                  "Confirmar"
                )}
              </button>
            </div>
          </div>
        </div>
      )}
    </main>
  );
}
