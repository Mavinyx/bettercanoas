import type { PontoColeta } from "../types/index.ts";
import { getPontoImagemUrl } from "../utils/pontoColetaInfo.ts";

interface ICardPontoColetaProps {
  ponto: PontoColeta;
  onSaibaMais: (ponto: PontoColeta) => void;
}

function CardPontoColeta({ ponto, onSaibaMais }: ICardPontoColetaProps) {
  const imagemUrl = getPontoImagemUrl(ponto.urlImg);

  return (
    <div className="card ui-card h-full">
      <div className="card-body justify-between gap-3 p-4">
        <div className="space-y-3">
          {imagemUrl && (
            <img
              src={imagemUrl}
              alt={`Foto de ${ponto.nome}`}
              className="h-44 w-full rounded-sm border border-[#c5cec7] object-cover shadow-xs"
            />
          )}
          <h2 className="card-title text-lg font-bold text-custom-primary">
            {ponto.nome}
          </h2>
        </div>

        <button
          type="button"
          onClick={() => onSaibaMais(ponto)}
          className="btn btn-sm bg-custom-primary hover:bg-[#2e4446] text-white border-none w-full"
        >
          <i className="fa-solid fa-circle-info" aria-hidden="true" />
          Saiba mais
        </button>
      </div>
    </div>
  );
}

export default CardPontoColeta;
