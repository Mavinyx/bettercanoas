import { useState } from "react";
import type { Material } from "../types";
import { getBadgeContrast } from "../utils/colorContrast";

interface ICardMaterial {
  material: Material;
  onSaibaMais: (material: Material) => void;
}

function CardMaterial({ material, onSaibaMais }: ICardMaterial) {
  const [imgError, setImgError] = useState(false);
  const badgeStyle = getBadgeContrast(material.corHex);
  const hasValidImg = Boolean(material.urlImg) && !imgError;

  return (
    <article className="card h-full w-full overflow-hidden rounded-2xl border border-[#e2dcce] bg-[#faf8f3] transition-colors duration-150 hover:border-[#b9b19f]">
      <div className="relative h-40 w-full overflow-hidden bg-[#ede7da] border-b border-[#e2dcce]">
        {hasValidImg ? (
          <img
            src={material.urlImg}
            alt={material.titulo}
            loading="lazy"
            onError={() => setImgError(true)}
            className="h-full w-full object-cover"
          />
        ) : (
          <div className="flex h-full w-full flex-col items-center justify-center gap-1.5 bg-[#ede7da] text-[#241d18]">
            <i className="fa-solid fa-recycle text-3xl text-[#5e642c]" aria-hidden="true" />
            <span className="text-xs font-semibold">
              Lixeira {material.corLixeira}
            </span>
          </div>
        )}

        <span
          className="absolute top-2.5 left-2.5 inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-xs font-bold"
          style={badgeStyle}
        >
          Lixeira {material.corLixeira}
        </span>
      </div>

      <div className="card-body justify-between gap-3 p-4">
        <h3 className="font-editorial text-lg font-medium leading-snug text-[#241d18]">
          {material.titulo}
        </h3>

        <button
          type="button"
          onClick={() => onSaibaMais(material)}
          className="btn btn-sm w-full rounded-full border-none bg-[#5e642c] text-[#faf8f3] hover:bg-[#4c5123]"
        >
          <span>Saiba mais</span>
          <i className="fa-solid fa-arrow-right text-[11px]" aria-hidden="true" />
        </button>
      </div>
    </article>
  );
}

export default CardMaterial;
