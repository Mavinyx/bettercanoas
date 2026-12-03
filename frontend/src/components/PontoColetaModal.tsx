import { useEffect, useId, useRef } from "react";
import type { PontoColeta } from "../types/index.ts";
import {
  getBairroNome,
  getMaterialTitulo,
  getPontoImagemUrl,
} from "../utils/pontoColetaInfo.ts";

interface PontoColetaModalProps {
  ponto: PontoColeta | null;
  onClose: () => void;
}

export default function PontoColetaModal({
  ponto,
  onClose,
}: PontoColetaModalProps) {
  const titleId = useId();
  const closeButtonRef = useRef<HTMLButtonElement | null>(null);

  useEffect(() => {
    if (!ponto) return;

    const previousFocused = document.activeElement as HTMLElement | null;
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    closeButtonRef.current?.focus();

    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === "Escape") {
        onClose();
      }
    }

    document.addEventListener("keydown", handleKeyDown);
    return () => {
      document.body.style.overflow = previousOverflow;
      document.removeEventListener("keydown", handleKeyDown);
      previousFocused?.focus?.();
    };
  }, [onClose, ponto]);

  if (!ponto) {
    return null;
  }

  const imagemUrl = getPontoImagemUrl(ponto.urlImg);
  const mapsUrl = `https://www.google.com/maps/search/?api=1&query=${ponto.latitude},${ponto.longitude}`;

  return (
    <div
      className="fixed inset-0 z-[1200] flex items-center justify-center bg-black/55 p-4 backdrop-blur-[2px]"
      onClick={onClose}
      role="presentation"
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby={titleId}
        className="relative w-full max-w-xl max-h-[90vh] overflow-y-auto rounded-2xl border border-[#c5cec7] bg-white shadow-2xl"
        onClick={(event) => event.stopPropagation()}
      >
        <button
          ref={closeButtonRef}
          type="button"
          onClick={onClose}
          aria-label="Fechar detalhes do ponto de coleta"
          className="btn btn-sm btn-circle bg-white/95 hover:bg-white text-custom-quinary border border-[#c5cec7] absolute top-3 right-3 z-10 shadow"
        >
          <i className="fa-solid fa-xmark" aria-hidden="true" />
        </button>

        {imagemUrl && (
          <img
            src={imagemUrl}
            alt={`Foto de ${ponto.nome}`}
            className="h-52 w-full object-cover border-b border-[#d9e0da]"
          />
        )}

        <div className="p-5 sm:p-6 space-y-4">
          <div>
            <span className="badge badge-sm bg-custom-secondary text-custom-quinary border border-[#a9cbb7] font-semibold mb-1.5">
              Bairro {ponto.bairro}
            </span>
            <h2
              id={titleId}
              className="text-2xl font-bold text-custom-primary leading-tight"
            >
              {ponto.nome}
            </h2>
          </div>

          <div className="space-y-2.5 rounded-xl bg-[#f5f8f6] border border-[#dce4de] p-4 text-sm text-custom-quinary">
            <p className="flex items-start gap-2.5">
              <i
                className="fa-solid fa-location-dot text-custom-primary mt-1 shrink-0"
                aria-hidden="true"
              />
              <span>
                <strong className="font-semibold">Endereço: </strong>
                {ponto.endereco}
              </span>
            </p>
            <p className="flex items-start gap-2.5">
              <i
                className="fa-regular fa-clock text-custom-primary mt-1 shrink-0"
                aria-hidden="true"
              />
              <span>
                <strong className="font-semibold">Horário: </strong>
                {ponto.horarioFuncionamento}
              </span>
            </p>
          </div>

          {ponto.bairrosProximos.length > 0 && (
            <div className="space-y-1.5">
              <h3 className="text-xs font-bold uppercase tracking-wide text-gray-600">
                Bairros atendidos / próximos
              </h3>
              <div className="flex flex-wrap gap-1.5">
                {ponto.bairrosProximos.map((bairroId) => (
                  <span
                    key={bairroId}
                    className="badge badge-sm bg-base-200 text-custom-quinary border border-[#d0d5ce]"
                  >
                    {getBairroNome(bairroId)}
                  </span>
                ))}
              </div>
            </div>
          )}

          {ponto.materiaisAceitos.length > 0 && (
            <div className="space-y-1.5">
              <h3 className="text-xs font-bold uppercase tracking-wide text-gray-600">
                Materiais aceitos
              </h3>
              <div className="flex flex-wrap gap-1.5">
                {ponto.materiaisAceitos.map((materialId) => (
                  <span
                    key={materialId}
                    className="badge badge-sm bg-[#e6f3ec] text-[#1f4432] border border-[#b8dac6] font-medium"
                  >
                    {getMaterialTitulo(materialId)}
                  </span>
                ))}
              </div>
            </div>
          )}

          <div className="flex flex-wrap items-center justify-end gap-2 pt-2 border-t border-[#e5ebe6]">
            <a
              href={mapsUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="btn btn-sm btn-outline border-custom-primary text-custom-primary hover:bg-custom-primary hover:text-white"
            >
              <i className="fa-solid fa-diamond-turn-right" aria-hidden="true" />
              Como chegar
            </a>
            <button
              type="button"
              onClick={onClose}
              className="btn btn-sm btn-primary text-white"
            >
              Fechar
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
