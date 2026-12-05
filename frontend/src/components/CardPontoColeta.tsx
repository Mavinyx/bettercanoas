import type { PontoColeta } from "../types/index.ts";
import { getPontoImagemUrl } from "../utils/pontoColetaInfo.ts";

interface ICardPontoColetaProps {
  ponto: PontoColeta;
  onSaibaMais: (ponto: PontoColeta) => void;
}

function CardPontoColeta({ ponto, onSaibaMais }: ICardPontoColetaProps) {
  const imagemUrl = getPontoImagemUrl(ponto.urlImg);

  return (
    <article className="card ui-card h-full overflow-hidden rounded-2xl transition-colors duration-150 hover:border-[#b9b19f]">
      <div className="card-body justify-between gap-3 p-4">
        <div className="space-y-3">
          {imagemUrl && (
            <img
              src={imagemUrl}
              alt={`Foto de ${ponto.nome}`}
              loading="lazy"
              className="h-36 w-full rounded-xl border border-[#e2dcce] object-cover"
            />
          )}
          <div>
            <span className="text-[11px] font-semibold uppercase tracking-wider text-[#6b6257]">
              Bairro {ponto.bairro}
            </span>
            <h3 className="font-editorial text-xl font-medium text-[#241d18] leading-snug mt-0.5">
              {ponto.nome}
            </h3>
          </div>
        </div>

        <button
          type="button"
          onClick={() => onSaibaMais(ponto)}
          className="btn btn-sm w-full rounded-full border-none bg-[#5e642c] text-[#faf8f3] hover:bg-[#4c5123]"
        >
          <span>Saiba mais</span>
          <i className="fa-solid fa-arrow-right text-[11px]" aria-hidden="true" />
        </button>
      </div>
    </article>
  );
}

export default CardPontoColeta;
