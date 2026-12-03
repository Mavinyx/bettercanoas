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
    <article className="card h-full w-full overflow-hidden rounded-2xl border border-[#c5cec7] bg-white shadow-sm transition-all duration-200 hover:-translate-y-0.5 hover:shadow-md">
      <div className="relative h-40 w-full overflow-hidden bg-[#eef3f0] border-b border-[#dce4de]">
        {hasValidImg ? (
          <img
            src={material.urlImg}
            alt={material.titulo}
            loading="lazy"
            onError={() => setImgError(true)}
            className="h-full w-full object-cover"
          />
        ) : (
          <div className="flex h-full w-full flex-col items-center justify-center gap-1.5 bg-[#e6eeea] text-custom-primary">
            <i className="fa-solid fa-recycle text-3xl" aria-hidden="true" />
            <span className="text-xs font-semibold">
              Lixeira {material.corLixeira}
            </span>
          </div>
        )}

        <span
          className="absolute top-2.5 left-2.5 inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-xs font-bold shadow-sm"
          style={badgeStyle}
        >
          Lixeira {material.corLixeira}
        </span>
      </div>

      <div className="card-body justify-between gap-3 p-4">
        <h3 className="card-title text-base font-bold leading-snug text-custom-quinary">
          {material.titulo}
        </h3>

        <button
          type="button"
          onClick={() => onSaibaMais(material)}
          className="btn btn-sm w-full border-none bg-custom-primary text-white hover:bg-[#2a3f41]"
        >
          <i className="fa-solid fa-circle-info" aria-hidden="true" />
          Saiba mais
        </button>
      </div>
    </article>
  );
}

export default CardMaterial;
