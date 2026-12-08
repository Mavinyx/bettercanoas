import { useEffect, useState } from "react";
import InspectorMap from "../components/InspectorMap";
import InspectorReportModal from "../components/InspectorReportModal";
import { bairroService } from "../services/bairroService";
import { inspectorService } from "../services/inspectorService";
import type { Bairro } from "../types";
import { CATEGORIA_LABELS, type CategoriaLixo } from "../types/denuncia";
import {
  getInspectorStatusBadgeClass,
  STATUS_DENUNCIA_LABELS,
  type InspectorMapItem,
  type InspectorReportDetail,
  type InspectorReportFilters,
  type InspectorReportSummary,
} from "../types/inspector";

const INITIAL_FILTERS: InspectorReportFilters = {
  status: "",
  bairroId: "",
  categoria: "",
  severidade: "",
  dataInicio: "",
  dataFim: "",
};

export default function InspectorPage() {
  const [filters, setFilters] =
    useState<InspectorReportFilters>(INITIAL_FILTERS);
  const [bairros, setBairros] = useState<Bairro[]>([]);

  const [mapItems, setMapItems] = useState<InspectorMapItem[]>([]);
  const [reports, setReports] = useState<InspectorReportSummary[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const [isLoadingData, setIsLoadingData] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [refreshKey, setRefreshKey] = useState(0);

  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [focusPosition, setFocusPosition] = useState<{
    latitude: number;
    longitude: number;
    key: number;
  } | null>(null);

  const [modalDetail, setModalDetail] = useState<InspectorReportDetail | null>(
    null
  );
  const [isLoadingDetail, setIsLoadingDetail] = useState(false);
  const [isUpdatingStatus, setIsUpdatingStatus] = useState(false);
  const [detailError, setDetailError] = useState<string | null>(null);

  useEffect(() => {
    bairroService
      .getBairros()
      .then((list) => setBairros(list))
      .catch(() => {
        // Silencioso: filtro de bairro fica vazio se falhar
      });
  }, []);

  useEffect(() => {
    let active = true;

    Promise.all([
      inspectorService.getMapReports(filters),
      inspectorService.getReports(filters, page, 15),
    ])
      .then(([mapRes, listRes]) => {
        if (!active) return;
        setMapItems(mapRes);
        setReports(listRes.content);
        setTotalPages(listRes.totalPages);
        setTotalElements(listRes.totalElements);
        setLoadError(null);
      })
      .catch((err) => {
        if (!active) return;
        setLoadError(
          err instanceof Error
            ? err.message
            : "Não foi possível carregar os dados de fiscalização."
        );
      })
      .finally(() => {
        if (active) {
          setIsLoadingData(false);
        }
      });

    return () => {
      active = false;
    };
  }, [filters, page, refreshKey]);

  async function handleOpenDetail(
    id: number,
    coords?: { latitude: number; longitude: number }
  ) {
    setSelectedId(id);
    if (coords) {
      setFocusPosition((prev) => ({
        latitude: coords.latitude,
        longitude: coords.longitude,
        key: (prev?.key ?? 0) + 1,
      }));
    }
    setIsLoadingDetail(true);
    setDetailError(null);
    setModalDetail(null);

    try {
      const detail = await inspectorService.getReportDetail(id);
      setModalDetail(detail);
    } catch (err) {
      setDetailError(
        err instanceof Error
          ? err.message
          : "Não foi possível carregar os detalhes da denúncia."
      );
    } finally {
      setIsLoadingDetail(false);
    }
  }

  async function handleConfirmCleaned(id: number) {
    setIsUpdatingStatus(true);
    setDetailError(null);
    try {
      const updated = await inspectorService.markAsCleaned(id);
      setModalDetail(updated);
      setIsLoadingData(true);
      setRefreshKey((k) => k + 1);
    } catch (err) {
      setDetailError(
        err instanceof Error
          ? err.message
          : "Não foi possível atualizar o status da denúncia."
      );
    } finally {
      setIsUpdatingStatus(false);
    }
  }

  function updateFilter<K extends keyof InspectorReportFilters>(
    key: K,
    value: InspectorReportFilters[K]
  ) {
    setIsLoadingData(true);
    setPage(0);
    setFilters((prev) => ({ ...prev, [key]: value }));
  }

  function handleClearFilters() {
    setIsLoadingData(true);
    setPage(0);
    setFilters(INITIAL_FILTERS);
  }

  return (
    <main className="mx-auto max-w-7xl px-4 py-6 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">
            Painel do Inspetor
          </h1>
          <p className="text-sm text-gray-600">
            Mapa de fiscalização e gestão de focos de descarte irregular em
            Canoas.
          </p>
        </div>
        <div className="text-sm font-medium text-gray-700 bg-white border border-gray-200 rounded-lg px-3 py-1.5 shadow-sm">
          {totalElements} denúncia(s) encontrada(s)
        </div>
      </div>

      {/* Filtros combinados */}
      <section className="rounded-xl border border-gray-200 bg-white p-4 shadow-sm">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-3">
          <label className="form-control w-full">
            <span className="label-text text-xs font-semibold text-gray-600 mb-1">
              Status
            </span>
            <select
              className="select select-bordered select-sm w-full"
              value={filters.status ?? ""}
              onChange={(e) =>
                updateFilter(
                  "status",
                  e.target.value as InspectorReportFilters["status"]
                )
              }
            >
              <option value="">Validadas e Limpas</option>
              <option value="VALIDATED">Validada</option>
              <option value="CLEANED">Limpo</option>
              <option value="REJECTED_AI">Rejeitada pela IA</option>
            </select>
          </label>

          <label className="form-control w-full">
            <span className="label-text text-xs font-semibold text-gray-600 mb-1">
              Bairro
            </span>
            <select
              className="select select-bordered select-sm w-full"
              value={filters.bairroId ?? ""}
              onChange={(e) => updateFilter("bairroId", e.target.value)}
            >
              <option value="">Todos os bairros</option>
              {bairros.map((bairro) => (
                <option key={bairro.id} value={String(bairro.id)}>
                  {bairro.nome}
                </option>
              ))}
            </select>
          </label>

          <label className="form-control w-full">
            <span className="label-text text-xs font-semibold text-gray-600 mb-1">
              Categoria
            </span>
            <select
              className="select select-bordered select-sm w-full"
              value={filters.categoria ?? ""}
              onChange={(e) =>
                updateFilter(
                  "categoria",
                  e.target.value as CategoriaLixo | ""
                )
              }
            >
              <option value="">Todas</option>
              {Object.entries(CATEGORIA_LABELS).map(([key, label]) => (
                <option key={key} value={key}>
                  {label}
                </option>
              ))}
            </select>
          </label>

          <label className="form-control w-full">
            <span className="label-text text-xs font-semibold text-gray-600 mb-1">
              Severidade
            </span>
            <select
              className="select select-bordered select-sm w-full"
              value={filters.severidade ?? ""}
              onChange={(e) => updateFilter("severidade", e.target.value)}
            >
              <option value="">Todas</option>
              {[1, 2, 3, 4, 5].map((sev) => (
                <option key={sev} value={String(sev)}>
                  Nível {sev}
                </option>
              ))}
            </select>
          </label>

          <label className="form-control w-full">
            <span className="label-text text-xs font-semibold text-gray-600 mb-1">
              Data inicial
            </span>
            <input
              type="date"
              className="input input-bordered input-sm w-full"
              value={filters.dataInicio ?? ""}
              onChange={(e) => updateFilter("dataInicio", e.target.value)}
            />
          </label>

          <label className="form-control w-full">
            <span className="label-text text-xs font-semibold text-gray-600 mb-1">
              Data final
            </span>
            <input
              type="date"
              className="input input-bordered input-sm w-full"
              value={filters.dataFim ?? ""}
              onChange={(e) => updateFilter("dataFim", e.target.value)}
            />
          </label>
        </div>

        <div className="mt-3 flex justify-end">
          <button
            type="button"
            onClick={handleClearFilters}
            className="btn btn-xs btn-ghost text-gray-600"
          >
            Limpar filtros
          </button>
        </div>
      </section>

      {loadError && (
        <div className="alert alert-error text-sm">
          <span>{loadError}</span>
        </div>
      )}

      {/* Mapa + Lista sincronizada */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        <div className="lg:col-span-7">
          <InspectorMap
            items={mapItems}
            selectedId={selectedId}
            focusPosition={focusPosition}
            onSelectReport={(id) => void handleOpenDetail(id)}
          />
        </div>

        <div className="lg:col-span-5 rounded-xl border border-gray-200 bg-white p-4 shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold text-gray-800">
              Denúncias ({totalElements})
            </h2>
            {isLoadingData && (
              <span className="loading loading-spinner loading-sm text-primary" />
            )}
          </div>

          {!isLoadingData && reports.length === 0 ? (
            <div className="py-10 text-center text-sm text-gray-500">
              Nenhuma denúncia encontrada com os filtros atuais.
            </div>
          ) : (
            <div className="space-y-2.5 max-h-[480px] overflow-y-auto pr-1">
              {reports.map((rep) => (
                <article
                  key={rep.id}
                  onClick={() =>
                    void handleOpenDetail(rep.id, {
                      latitude: rep.latitude,
                      longitude: rep.longitude,
                    })
                  }
                  className={`cursor-pointer rounded-lg border p-3 transition hover:border-primary ${
                    selectedId === rep.id
                      ? "border-primary bg-green-50/40"
                      : "border-gray-200 bg-gray-50/60"
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-semibold text-sm text-gray-800">
                      #{rep.id} •{" "}
                      {CATEGORIA_LABELS[rep.categoria] ?? rep.categoria}
                    </span>
                    <span
                      className={`badge badge-sm font-semibold ${getInspectorStatusBadgeClass(
                        rep.status
                      )}`}
                    >
                      {STATUS_DENUNCIA_LABELS[rep.status] ?? rep.status}
                    </span>
                  </div>
                  <p className="text-xs text-gray-600 mt-1 truncate">
                    {rep.endereco || "Endereço não informado"}
                  </p>
                  <div className="mt-1.5 flex items-center justify-between text-[11px] text-gray-500">
                    <span>
                      Severidade: {rep.severidade}/5 • Dano: {rep.dano}
                    </span>
                    <span>
                      {new Date(rep.criadoEm).toLocaleDateString("pt-BR")}
                    </span>
                  </div>
                </article>
              ))}
            </div>
          )}

          {totalPages > 1 && (
            <div className="flex items-center justify-between pt-2 border-t border-gray-100">
              <button
                type="button"
                disabled={page <= 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                className="btn btn-xs btn-outline"
              >
                Anterior
              </button>
              <span className="text-xs text-gray-600">
                Página {page + 1} de {totalPages}
              </span>
              <button
                type="button"
                disabled={page + 1 >= totalPages}
                onClick={() => setPage((p) => p + 1)}
                className="btn btn-xs btn-outline"
              >
                Próxima
              </button>
            </div>
          )}
        </div>
      </div>

      <InspectorReportModal
        detail={modalDetail}
        isLoading={isLoadingDetail}
        isUpdating={isUpdatingStatus}
        error={detailError}
        onClose={() => {
          setModalDetail(null);
          setDetailError(null);
        }}
        onConfirmCleaned={handleConfirmCleaned}
      />
    </main>
  );
}
