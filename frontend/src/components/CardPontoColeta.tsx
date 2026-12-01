import type{ PontoColeta } from "../types/index.ts";

const imagens = import.meta.glob<string>("../assets/ecopontos/*", {
  eager: true,
  query: "?url",
  import: "default",
});

interface ICardPontoColetaProps {
  ponto: PontoColeta;
}

function CardPontoColeta({ ponto }: ICardPontoColetaProps) {
  return (
    <div className="card ui-card h-full">
      <div className="card-body gap-2 p-4">
        <img
          src={imagens[ponto.urlImg]}
          alt={`Foto de ${ponto.nome}`}
          className="h-44 w-full rounded-sm border border-[#c5cec7] object-cover shadow-xs"
        />
        <h2 className="card-title text-lg font-bold text-custom-primary">
          {ponto.nome}
        </h2>
        <p className="text-sm text-custom-quinary">{ponto.endereco}</p>
        <p className="text-xs font-medium text-custom-quinary">
          {ponto.horarioFuncionamento}
        </p>
      </div>
    </div>
  );
}

export default CardPontoColeta;