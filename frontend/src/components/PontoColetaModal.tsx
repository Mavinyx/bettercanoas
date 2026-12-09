import { useEffect, useId, useRef } from "react";
import type { Bairro, Material, PontoColeta } from "../types/index.ts";
import {
  getBairroNome,
  getMaterialTitulo,
  getPontoImagemUrl,
} from "../utils/pontoColetaInfo.ts";

interface PontoColetaModalProps {
  ponto: PontoColeta | null;
  bairros?: Bairro[];
  materiais?: Material[];
  onClose: () => void;
}

export default function PontoColetaModal({
  ponto,
  bairros = [],
  materiais = [],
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
      className="fixed inset-0 z-[1200] flex items-center justify-center bg-[#241d18]/65 p-4"
      onClick={onClose}
      role="presentation"
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby={titleId}
        className="relative w-full max-w-xl max-h-[90vh] overflow-y-auto rounded-3xl border border-[#e2dcce] bg-[#faf8f3]"
        onClick={(event) => event.stopPropagation()}
      >
        <button
          ref={closeButtonRef}
          type="button"
          onClick={onClose}
          aria-label="Fechar detalhes do ponto de coleta"
          className="btn btn-sm btn-circle bg-[#faf8f3] hover:bg-[#ede7da] text-[#241d18] border border-[#e2dcce] absolute top-3 right-3 z-10"
        >
          <i className="fa-solid fa-xmark" aria-hidden="true" />
        </button>

        {imagemUrl && (
          <img
            src={imagemUrl}
            alt={`Foto de ${ponto.nome}`}
            className="h-52 w-full object-cover border-b border-[#e2dcce]"
          />
        )}

        <div className="p-5 sm:p-6 space-y-4">
          <div>
            <span className="inline-block rounded-full bg-[#dfdec8] px-3 py-0.5 text-xs font-semibold text-[#241d18] mb-1.5">
              Bairro {ponto.bairro}
            </span>
            <h2
              id={titleId}
              className="font-editorial text-2xl font-medium text-[#241d18] leading-tight"
            >
              {ponto.nome}
            </h2>
          </div>

          <div className="space-y-2.5 rounded-2xl bg-[#f5f1e8] border border-[#e2dcce] p-4 text-sm text-[#241d18]">
            <p className="flex items-start gap-2.5">
              <i
                className="fa-solid fa-location-dot text-[#5e642c] mt-1 shrink-0"
                aria-hidden="true"
              />
              <span>
                <strong className="font-semibold">Endereço: </strong>
                {ponto.endereco}
              </span>
            </p>
            <p className="flex items-start gap-2.5">
              <i
                className="fa-regular fa-clock text-[#5e642c] mt-1 shrink-0"
                aria-hidden="true"
              />
              <span>
                <strong className="font-semibold">Horário: </strong>
                {ponto.horarioFuncionamento}
              </span>
            </p>
            {ponto.observacoes && (
              <p className="flex items-start gap-2.5">
                <i
                  className="fa-solid fa-circle-info text-[#5e642c] mt-1 shrink-0"
                  aria-hidden="true"
                />
                <span>
                  <strong className="font-semibold">Detalhes: </strong>
                  {ponto.observacoes}
                </span>
              </p>
            )}
          </div>

          {ponto.bairrosProximos.length > 0 && (
            <div className="space-y-1.5">
              <h3 className="text-xs font-bold uppercase tracking-wide text-[#6b6257]">
                Bairros atendidos / próximos
              </h3>
              <div className="flex flex-wrap gap-1.5">
                {ponto.bairrosProximos.map((bairroSlug) => (
                  <span
                    key={bairroSlug}
                    className="badge badge-sm bg-[#ede7da] text-[#241d18] border border-[#e2dcce]"
                  >
                    {getBairroNome(bairroSlug, bairros)}
                  </span>
                ))}
              </div>
            </div>
          )}

          {ponto.materiaisAceitos.length > 0 && (
            <div className="space-y-1.5">
              <h3 className="text-xs font-bold uppercase tracking-wide text-[#6b6257]">
                Materiais aceitos
              </h3>
              <div className="flex flex-wrap gap-1.5">
                {ponto.materiaisAceitos.map((materialId) => (
                  <span
                    key={materialId}
                    className="badge badge-sm bg-[#dfdec8] text-[#241d18] border border-[#c9c7ae] font-medium"
                  >
                    {getMaterialTitulo(materialId, materiais)}
                  </span>
                ))}
              </div>
            </div>
          )}

          <div className="flex flex-wrap items-center justify-end gap-2 pt-2 border-t border-[#e2dcce]">
            <a
              href={mapsUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="btn btn-sm rounded-full btn-outline border-[#5e642c] text-[#5e642c] hover:bg-[#5e642c] hover:text-[#faf8f3]"
            >
              <i className="fa-solid fa-diamond-turn-right" aria-hidden="true" />
              Como chegar
            </a>
            <button
              type="button"
              onClick={onClose}
              className="btn btn-sm rounded-full border-none bg-[#5e642c] px-5 text-[#faf8f3] hover:bg-[#4c5123]"
            >
              Fechar
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
