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
      className="fixed inset-0 z-[1200] flex items-center justify-center bg-black/60 p-4 backdrop-blur-[2px]"
      onClick={onClose}
      role="presentation"
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby={titleId}
        className="relative w-full max-w-lg max-h-[90vh] overflow-y-auto rounded-2xl border border-[#c5cec7] bg-white shadow-2xl"
        onClick={(event) => event.stopPropagation()}
      >
        <button
          ref={closeButtonRef}
          type="button"
          onClick={onClose}
          aria-label="Fechar informações do material"
          className="btn btn-sm btn-circle absolute top-3 right-3 z-10 border border-[#c5cec7] bg-white text-custom-quinary shadow hover:bg-gray-100"
        >
          <i className="fa-solid fa-xmark" aria-hidden="true" />
        </button>

        {showImage && (
          <img
            src={material.urlImg}
            alt={material.titulo}
            onError={() => setFailedUrl(material.urlImg ?? null)}
            className="h-52 w-full border-b border-[#dce4de] object-cover"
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
              className="text-2xl font-bold leading-tight text-custom-quinary"
            >
              {material.titulo}
            </h2>
          </div>

          <div className="space-y-3 rounded-xl border border-[#d6e0d9] bg-[#f4f8f5] p-4 text-sm text-custom-quinary">
            <p>
              <strong className="font-bold text-custom-primary">Origem: </strong>
              {material.origem}
            </p>
            <p>
              <strong className="font-bold text-custom-primary">Composição: </strong>
              {material.composicao}
            </p>
            <p className="leading-relaxed">
              <strong className="font-bold text-custom-primary">
                Como descartar:{" "}
              </strong>
              {material.orientacao}
            </p>
          </div>

          {material.keywords.length > 0 && (
            <div className="space-y-1.5">
              <h3 className="text-xs font-bold uppercase tracking-wide text-[#495755]">
                Exemplos relacionados
              </h3>
              <div className="flex flex-wrap gap-1.5">
                {material.keywords.map((kw) => (
                  <span
                    key={kw}
                    className="badge badge-sm border border-[#c5cec7] bg-[#eef3f0] text-custom-quinary font-medium"
                  >
                    {kw}
                  </span>
                ))}
              </div>
            </div>
          )}

          <div className="flex justify-end border-t border-[#e5ebe6] pt-3">
            <button
              type="button"
              onClick={onClose}
              className="btn btn-sm border-none bg-custom-primary text-white hover:bg-[#2a3f41]"
            >
              Fechar
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
