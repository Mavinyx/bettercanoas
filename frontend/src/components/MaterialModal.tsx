import { useEffect, useId, useRef, useState } from "react";
import type { Material } from "../types";
import { getBadgeContrast } from "../utils/colorContrast";

interface MaterialModalProps {
  material: Material | null;
  onClose: () => void;
}

export default function MaterialModal({
  material,
  onClose,
}: MaterialModalProps) {
  const titleId = useId();
  const closeButtonRef = useRef<HTMLButtonElement | null>(null);
  const [failedUrl, setFailedUrl] = useState<string | null>(null);

  useEffect(() => {
    if (!material) return;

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
  }, [material, onClose]);

  if (!material) {
    return null;
  }

  const badgeStyle = getBadgeContrast(material.corHex);
  const showImage = Boolean(material.urlImg) && failedUrl !== material.urlImg;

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
        className="relative w-full max-w-lg max-h-[90vh] overflow-y-auto rounded-3xl border border-[#e2dcce] bg-[#faf8f3]"
        onClick={(event) => event.stopPropagation()}
      >
        <button
          ref={closeButtonRef}
          type="button"
          onClick={onClose}
          aria-label="Fechar informações do material"
          className="btn btn-sm btn-circle absolute top-3 right-3 z-10 border border-[#e2dcce] bg-[#faf8f3] text-[#241d18] hover:bg-[#ede7da]"
        >
          <i className="fa-solid fa-xmark" aria-hidden="true" />
        </button>

        {showImage && (
          <img
            src={material.urlImg}
            alt={material.titulo}
            onError={() => setFailedUrl(material.urlImg ?? null)}
            className="h-52 w-full border-b border-[#e2dcce] object-cover"
          />
        )}

        <div className="space-y-4 p-5 sm:p-6">
          <div className="space-y-2">
            <span
              className="inline-flex items-center gap-1.5 rounded-full border px-3 py-1 text-xs font-bold"
              style={badgeStyle}
            >
              Lixeira {material.corLixeira}
            </span>
            <h2
              id={titleId}
              className="font-editorial text-2xl font-medium leading-tight text-[#241d18]"
            >
              {material.titulo}
            </h2>
          </div>

          <div className="space-y-3 rounded-2xl border border-[#e2dcce] bg-[#f5f1e8] p-4 text-sm text-[#241d18]">
            <p>
              <strong className="font-bold text-[#5e642c]">Origem: </strong>
              {material.origem}
            </p>
            <p>
              <strong className="font-bold text-[#5e642c]">Composição: </strong>
              {material.composicao}
            </p>
            <p className="leading-relaxed">
              <strong className="font-bold text-[#5e642c]">
                Como descartar:{" "}
              </strong>
              {material.orientacao}
            </p>
          </div>

          {material.keywords.length > 0 && (
            <div className="space-y-1.5">
              <h3 className="text-xs font-bold uppercase tracking-wide text-[#6b6257]">
                Exemplos relacionados
              </h3>
              <div className="flex flex-wrap gap-1.5">
                {material.keywords.map((kw) => (
                  <span
                    key={kw}
                    className="badge badge-sm border border-[#e2dcce] bg-[#ede7da] text-[#241d18] font-medium"
                  >
                    {kw}
                  </span>
                ))}
              </div>
            </div>
          )}

          <div className="flex justify-end border-t border-[#e2dcce] pt-3">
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
