export type CorLixeira = "verde" | "azul" | "marrom" | "amarelo" | "roxo" | "cinza";

interface LixeiraPalette {
  corpo: string;
  sombra: string;
  detalhe: string;
}

const PALETTES: Record<CorLixeira, LixeiraPalette> = {
  verde: {
    corpo: "#2F9854",
    sombra: "#237A43",
    detalhe: "#8EDB86",
  },
  azul: {
    corpo: "#347FAE",
    sombra: "#28658E",
    detalhe: "#A9D8EE",
  },
  marrom: {
    corpo: "#8A542D",
    sombra: "#6F4023",
    detalhe: "#D7B18A",
  },
  amarelo: {
    corpo: "#D5A928",
    sombra: "#B88B19",
    detalhe: "#F5E08A",
  },
  roxo: {
    corpo: "#8756A8",
    sombra: "#694087",
    detalhe: "#D2B5E8",
  },
  cinza: {
    corpo: "#4B5563",
    sombra: "#374151",
    detalhe: "#D1D5DB",
  },
};

interface LixeiraIconProps {
  cor: CorLixeira;
  className?: string;
}

export default function LixeiraIcon({ cor, className = "" }: LixeiraIconProps) {
  const palette = PALETTES[cor];

  return (
    <svg
      xmlns="http://www.w3.org/2000/svg"
      viewBox="0 0 100 110"
      aria-hidden="true"
      className={`lixeira-svg ${className}`.trim()}
    >
      {/* Corpo */}
      <path d="M27 37 L73 37 L68 99 Q50 105 32 99 Z" fill={palette.corpo} />
      {/* Frente em leve sombra */}
      <path
        d="M50 38 L73 37 L68 99 Q59 102 50 102 Z"
        fill={palette.sombra}
        opacity=".22"
      />
      {/* Detalhes frontais */}
      <g fill={palette.detalhe}>
        <rect x="39" y="51" width="22" height="4" rx="2" />
        <rect x="41" y="65" width="18" height="4" rx="2" />
        <rect x="43" y="79" width="14" height="4" rx="2" />
      </g>
      {/* Tampa separada e animável */}
      <g className="lixeira-svg__tampa">
        <rect x="17" y="25" width="66" height="10" rx="3" fill={palette.sombra} />
        <rect x="39" y="17" width="22" height="7" rx="2" fill={palette.corpo} />
      </g>
    </svg>
  );
}
