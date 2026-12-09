import { useEffect, useState } from "react";
import { inspectorService } from "../services/inspectorService";
import { CATEGORIA_LABELS } from "../types/denuncia";
import {
  getInspectorStatusBadgeClass,
  STATUS_DENUNCIA_LABELS,
  type InspectorReportDetail,
} from "../types/inspector";

interface InspectorReportModalProps {
  detail: InspectorReportDetail | null;
  isLoading: boolean;
  isUpdating: boolean;
  error: string | null;
  onClose: () => void;
  onConfirmCleaned: (id: number) => Promise<void>;
}

export default function InspectorReportModal({
  detail,
  isLoading,
  isUpdating,
  error,
  onClose,
  onConfirmCleaned,
}: InspectorReportModalProps) {
  const [imageState, setImageState] = useState<{
    sourceUrl: string;
    objectUrl: string | null;
    error: boolean;
  } | null>(null);
  const [confirmingId, setConfirmingId] = useState<number | null>(null);

  const confirming = Boolean(detail && confirmingId === detail.id);
  const imagemUrl = detail?.imagemUrl ?? null;
  const imageLoading = Boolean(imagemUrl && imageState?.sourceUrl !== imagemUrl);
  const imageError = Boolean(
    imagemUrl && imageState?.sourceUrl === imagemUrl && imageState.error
  );
  const imageObjectUrl =
    imagemUrl && imageState?.sourceUrl === imagemUrl
      ? imageState.objectUrl
      : null;

  useEffect(() => {
    if (!imagemUrl) {
      return;
    }

    let active = true;
    let createdUrl: string | null = null;

    inspectorService
      .fetchReportImageBlobUrl(imagemUrl)
      .then((url) => {
        if (!active) {
          URL.revokeObjectURL(url);
          return;
        }
        createdUrl = url;
        setImageState({ sourceUrl: imagemUrl, objectUrl: url, error: false });
      })
      .catch(() => {
        if (active) {
          setImageState({ sourceUrl: imagemUrl, objectUrl: null, error: true });
        }
      });

    return () => {
      active = false;
      if (createdUrl) {
        URL.revokeObjectURL(createdUrl);
      }
    };
  }, [imagemUrl]);

  if (!detail && !isLoading && !error) {
    return null;
  }

  return (
    <div
      className="fixed inset-0 z-[1000] flex items-center justify-center bg-black/50 p-4"
      role="dialog"
      aria-modal="true"
      aria-label="Detalhes da denúncia"
    >
      <div className="bg-white rounded-2xl shadow-xl max-w-2xl w-full max-h-[90vh] overflow-y-auto p-6 space-y-4">
        <div className="flex items-center justify-between border-b border-gray-200 pb-3">
          <h2 className="text-lg font-bold text-gray-800">
            {detail ? `Denúncia #${detail.id}` : "Detalhes da Denúncia"}
          </h2>
          <button
            type="button"
            onClick={onClose}
            className="btn btn-sm btn-ghost btn-circle"
            aria-label="Fechar detalhes"
          >
            <i className="fa-solid fa-xmark" />
          </button>
        </div>

        {isLoading ? (
          <div className="py-12 flex justify-center">
            <span className="loading loading-spinner loading-lg text-primary" />
          </div>
        ) : error ? (
          <div className="alert alert-error text-sm">{error}</div>
        ) : detail ? (
          <>
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span
                className={`badge font-semibold ${getInspectorStatusBadgeClass(
                  detail.status
                )}`}
              >
                {STATUS_DENUNCIA_LABELS[detail.status] ?? detail.status}
              </span>
              <span className="text-xs text-gray-500">
                Registrada em{" "}
                {new Date(detail.criadoEm).toLocaleString("pt-BR")}
              </span>
            </div>

            {detail.imagemUrl ? (
              <div className="rounded-xl overflow-hidden border border-gray-200 bg-gray-100 min-h-[200px] flex items-center justify-center">
                {imageLoading ? (
                  <span className="loading loading-spinner loading-md text-primary" />
                ) : imageError || !imageObjectUrl ? (
                  <span className="text-xs text-gray-500 p-4">
                    Não foi possível carregar a imagem da denúncia.
                  </span>
                ) : (
                  <img
                    src={imageObjectUrl}
                    alt={`Foto da denúncia #${detail.id}`}
                    className="max-h-72 w-full object-contain"
                  />
                )}
              </div>
            ) : (
              <div className="rounded-xl border border-dashed border-gray-300 p-6 text-center text-xs text-gray-500">
                Sem imagem anexada para esta denúncia.
              </div>
            )}

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-sm bg-gray-50 rounded-xl p-4 border border-gray-200">
              <div>
                <span className="text-xs text-gray-500 block">Endereço</span>
                <span className="font-medium text-gray-800">
                  {detail.endereco || "Não informado"}
                </span>
              </div>
              <div>
                <span className="text-xs text-gray-500 block">Coordenadas</span>
                <span className="font-medium text-gray-800">
                  {detail.latitude.toFixed(5)}, {detail.longitude.toFixed(5)}
                </span>
              </div>
              <div>
                <span className="text-xs text-gray-500 block">Categoria</span>
                <span className="font-medium text-gray-800">
                  {CATEGORIA_LABELS[detail.categoria] ?? detail.categoria}
                </span>
              </div>
              <div>
                <span className="text-xs text-gray-500 block">
                  Severidade / Dano
                </span>
                <span className="font-medium text-gray-800">
                  {detail.severidade}/5 ({detail.dano} HP)
                </span>
              </div>
              {detail.usuario && (
                <div>
                  <span className="text-xs text-gray-500 block">
                    Denunciante
                  </span>
                  <span className="font-medium text-gray-800">
                    {detail.usuario.nome || detail.usuario.login}
                  </span>
                </div>
              )}
              {detail.inimigo && (
                <div>
                  <span className="text-xs text-gray-500 block">
                    Inimigo / Bairro
                  </span>
                  <span className="font-medium text-gray-800">
                    {detail.inimigo.nome} ({detail.inimigo.bairro})
                  </span>
                </div>
              )}
            </div>

            {detail.justificativaIa && (
              <div className="rounded-xl border border-blue-100 bg-blue-50/60 p-3.5 text-sm text-gray-700">
                <strong className="block text-xs text-blue-900 mb-1">
                  Justificativa da IA
                </strong>
                {detail.justificativaIa}
              </div>
            )}

            <div className="flex flex-wrap items-center justify-end gap-2 pt-2 border-t border-gray-200">
              <button
                type="button"
                onClick={onClose}
                className="btn btn-sm btn-ghost"
              >
                Fechar
              </button>

              {detail.status === "VALIDATED" &&
                (!confirming ? (
                  <button
                    type="button"
                    onClick={() => setConfirmingId(detail.id)}
                    className="btn btn-sm btn-success text-green-950"
                  >
                    <i className="fa-solid fa-broom" />
                    Marcar como Limpo
                  </button>
                ) : (
                  <div className="flex items-center gap-2">
                    <span className="text-xs text-gray-600 font-medium">
                      Confirmar limpeza do foco?
                    </span>
                    <button
                      type="button"
                      disabled={isUpdating}
                      onClick={() => setConfirmingId(null)}
                      className="btn btn-xs btn-ghost"
                    >
                      Cancelar
                    </button>
                    <button
                      type="button"
                      disabled={isUpdating}
                      onClick={() => void onConfirmCleaned(detail.id)}
                      className="btn btn-sm btn-success text-green-950"
                    >
                      {isUpdating ? (
                        <span className="loading loading-spinner loading-xs" />
                      ) : (
                        "Confirmar Limpeza"
                      )}
                    </button>
                  </div>
                ))}
            </div>
          </>
        ) : null}
      </div>
    </div>
  );
}
