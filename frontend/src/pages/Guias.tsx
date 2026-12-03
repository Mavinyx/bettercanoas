import { useMemo, useState } from "react";
import MaterialData from "../data/materiais.json";
import type { Material } from "../types";
import CardMaterial from "../components/CardMaterial";
import MaterialModal from "../components/MaterialModal";
import {
  getCoresDisponiveis,
  searchSimilarMaterials,
} from "../utils/materialSearch";
import "../css/pages/guias.css";

const SUGESTOES_DUVIDA = [
  "Óleo de cozinha",
  "Pilhas e baterias",
  "Vidro quebrado",
  "Móveis velhos",
  "Remédios vencidos",
];

export default function Guias() {
  const materiais: Material[] = MaterialData;

  const [duvida, setDuvida] = useState("");
  const [corSelecionada, setCorSelecionada] = useState<string>("TODAS");
  const [materialSelecionado, setMaterialSelecionado] =
    useState<Material | null>(null);

  const coresDisponiveis = useMemo(
    () => getCoresDisponiveis(materiais),
    [materiais]
  );

  const resultadosSemelhantes = useMemo(
    () => searchSimilarMaterials(materiais, duvida, 6),
    [materiais, duvida]
  );

  const materiaisPorCor = useMemo(() => {
    if (corSelecionada === "TODAS") {
      return materiais;
    }
    return materiais.filter((m) => m.corLixeira === corSelecionada);
  }, [materiais, corSelecionada]);

  const temDuvidaDigitada = duvida.trim().length > 0;

  return (
    <main className="guias-page">
      <div className="guias-shell">
        <header className="guias-header">
          <h1 className="guias-title">Guias de descarte</h1>
          <p className="guias-description">
            Tire sua dúvida sobre onde descartar um item ou explore os materiais pela cor da lixeira.
          </p>
        </header>

        <div className="guias-layout">
          {/* Container 1: Busca por dúvida e resultados semelhantes */}
          <section
            aria-labelledby="titulo-duvida"
            className="guias-panel guias-duvida-panel space-y-4"
          >
            <div>
              <h2
                id="titulo-duvida"
                className="text-xl font-bold text-custom-primary flex items-center gap-2"
              >
                <i className="fa-solid fa-magnifying-glass" aria-hidden="true" />
                Qual é a sua dúvida?
              </h2>
              <p className="text-sm text-[#354442] mt-1">
                Digite o nome do resíduo ou faça uma pergunta para ver os guias semelhantes.
              </p>
            </div>

            <div className="space-y-2">
              <label htmlFor="campo-duvida-material" className="sr-only">
                Digite sua dúvida sobre descarte de material
              </label>
              <div className="join w-full">
                <input
                  id="campo-duvida-material"
                  type="search"
                  value={duvida}
                  onChange={(e) => setDuvida(e.target.value)}
                  placeholder="Ex.: óleo de fritura, pilha, vidro..."
                  className="input input-bordered join-item w-full border-[#b8c4bc] bg-white text-sm text-custom-quinary placeholder:text-[#5c6b68]"
                />
                {temDuvidaDigitada && (
                  <button
                    type="button"
                    onClick={() => setDuvida("")}
                    aria-label="Limpar dúvida"
                    className="btn btn-outline join-item border-[#b8c4bc] bg-white text-custom-quinary hover:bg-gray-100"
                  >
                    <i className="fa-solid fa-xmark" aria-hidden="true" />
                  </button>
                )}
              </div>

              <div className="flex flex-wrap gap-1.5 pt-1">
                {SUGESTOES_DUVIDA.map((sugestao) => (
                  <button
                    key={sugestao}
                    type="button"
                    onClick={() => setDuvida(sugestao)}
                    className="badge badge-sm border border-[#b8c4bc] bg-[#eef3f0] text-custom-quinary hover:bg-custom-secondary cursor-pointer py-2.5 px-2.5 font-medium transition-colors"
                  >
                    {sugestao}
                  </button>
                ))}
              </div>
            </div>

            {temDuvidaDigitada ? (
              <div className="space-y-3 pt-1">
                <div className="flex items-center justify-between text-xs font-bold text-custom-primary">
                  <span>
                    {resultadosSemelhantes.length > 0
                      ? `${resultadosSemelhantes.length} guia(s) semelhante(s) encontrado(s)`
                      : "Nenhum guia semelhante encontrado"}
                  </span>
                </div>

                {resultadosSemelhantes.length === 0 ? (
                  <div className="rounded-xl border border-amber-400 bg-amber-50 p-3.5 text-sm text-amber-950">
                    Não encontramos correspondência para{" "}
                    <strong>&ldquo;{duvida}&rdquo;</strong>. Tente outra palavra-chave ou filtre os materiais por cor ao lado.
                  </div>
                ) : (
                  <div className="space-y-2.5 max-h-[54vh] overflow-y-auto pr-1">
                    {resultadosSemelhantes.map((item) => (
                      <article
                        key={item.id}
                        className="rounded-xl border border-[#c5cec7] bg-white p-3.5 shadow-xs space-y-2"
                      >
                        <div className="flex items-center justify-between gap-2">
                          <h3 className="font-bold text-sm text-custom-quinary">
                            {item.titulo}
                          </h3>
                          <span className="inline-flex items-center gap-1.5 text-xs font-bold text-custom-quinary shrink-0">
                            <span
                              aria-hidden="true"
                              className="inline-block h-3.5 w-3.5 rounded-sm border border-[#495755]"
                              style={{ backgroundColor: item.corHex }}
                            />
                            {item.corLixeira}
                          </span>
                        </div>
                        <p className="text-xs text-[#354442] leading-relaxed">
                          {item.orientacao}
                        </p>
                        <div className="flex justify-end">
                          <button
                            type="button"
                            onClick={() => setMaterialSelecionado(item)}
                            className="btn btn-xs border-none bg-custom-primary text-white hover:bg-[#2a3f41]"
                          >
                            Saiba mais
                          </button>
                        </div>
                      </article>
                    ))}
                  </div>
                )}
              </div>
            ) : (
              <div className="rounded-xl border border-dashed border-[#a5bcae] bg-[#edf6f0] p-4 text-xs sm:text-sm text-[#243432] space-y-1">
                <p className="font-bold text-custom-primary">
                  <i className="fa-regular fa-lightbulb mr-1.5" aria-hidden="true" />
                  Dica rápida
                </p>
                <p>
                  Escreva o objeto que você quer descartar (como <em>isopor</em>, <em>lâmpada</em>, <em>sofá</em> ou <em>restos de obra</em>) para ver imediatamente a cor da lixeira e o destino correto.
                </p>
              </div>
            )}
          </section>

          {/* Container 2: Catálogo de guias com cards modernizados e filtro por cor */}
          <section aria-labelledby="titulo-catalogo" className="guias-panel space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <h2
                  id="titulo-catalogo"
                  className="text-xl font-bold text-custom-primary flex items-center gap-2"
                >
                  <i className="fa-solid fa-recycle" aria-hidden="true" />
                  Guias por cor de lixeira
                </h2>
                <p className="text-sm text-[#354442]">
                  Exibindo {materiaisPorCor.length} de {materiais.length} materiais
                </p>
              </div>
            </div>

            <div
              role="group"
              aria-label="Filtrar guias por cor da lixeira"
              className="flex flex-wrap gap-2"
            >
              <button
                type="button"
                aria-pressed={corSelecionada === "TODAS"}
                onClick={() => setCorSelecionada("TODAS")}
                className={`btn btn-xs sm:btn-sm rounded-full ${
                  corSelecionada === "TODAS"
                    ? "bg-custom-primary text-white border-custom-primary hover:bg-[#2a3f41]"
                    : "bg-[#f2f6f4] text-custom-quinary border-[#b8c4bc] hover:bg-[#e3ece7]"
                }`}
              >
                Todas ({materiais.length})
              </button>

              {coresDisponiveis.map(({ cor, corHex, count }) => {
                const active = corSelecionada === cor;
                return (
                  <button
                    key={cor}
                    type="button"
                    aria-pressed={active}
                    onClick={() =>
                      setCorSelecionada(active ? "TODAS" : cor)
                    }
                    className={`btn btn-xs sm:btn-sm rounded-full gap-1.5 ${
                      active
                        ? "bg-custom-primary text-white border-custom-primary hover:bg-[#2a3f41]"
                        : "bg-[#f2f6f4] text-custom-quinary border-[#b8c4bc] hover:bg-[#e3ece7]"
                    }`}
                  >
                    <span
                      aria-hidden="true"
                      className="inline-block h-3.5 w-3.5 rounded-full border border-[#495755] shrink-0"
                      style={{ backgroundColor: corHex }}
                    />
                    <span>
                      {cor} ({count})
                    </span>
                  </button>
                );
              })}
            </div>

            <div className="guias-grid">
              {materiaisPorCor.map((material) => (
                <CardMaterial
                  key={material.id}
                  material={material}
                  onSaibaMais={setMaterialSelecionado}
                />
              ))}
            </div>
          </section>
        </div>
      </div>

      <MaterialModal
        material={materialSelecionado}
        onClose={() => setMaterialSelecionado(null)}
      />
    </main>
  );
}
