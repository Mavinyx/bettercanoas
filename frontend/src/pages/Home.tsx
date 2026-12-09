import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import BarraBusca from "../components/BarraBusca.tsx";
import type { Bairro, Material, PontoColeta } from "../types/index.ts";
import { bairroService } from "../services/bairroService.ts";
import { usePersistedState } from "../hooks/usePersistedState.ts";
import { materialService } from "../services/materialService.ts";
import { pontoColetaService } from "../services/pontoColetaService.ts";
import CardPontoColeta from "../components/CardPontoColeta.tsx";
import PontoColetaModal from "../components/PontoColetaModal.tsx";
import Map from "../components/Map.tsx";
import pracaAviaoImg from "../assets/praca-aviao.jpg";
import "../css/pages/home.css";

interface FaqItem {
  pergunta: string;
  resposta: string;
}

const FAQ_ITEMS: FaqItem[] = [
  {
    pergunta: "O que posso entregar nos Ecopontos de Canoas?",
    resposta:
      "Os 5 Ecopontos recebem entulho limpo de obra, madeira, galhos de poda, móveis velhos, eletroeletrônicos, óleo de cozinha em garrafa PET e materiais recicláveis (papel, plástico, vidro e metal).",
  },
  {
    pergunta: "Quais materiais não são aceitos nos Ecopontos?",
    resposta:
      "Resíduos hospitalares, medicamentos vencidos, gesso, amianto, tintas, solventes, pilhas/baterias soltas, lâmpadas e animais mortos exigem logística reversa ou recolhimento especializado.",
  },
  {
    pergunta: "Como funciona a coleta seletiva e quem recolhe no meu bairro?",
    resposta:
      "A coleta seletiva porta a porta é feita pelas 8 cooperativas parceiras de Canoas (Cooarlas, Coopcamate, Coopermag, Renascer, Mãos Dadas, Mato Grande Canoense, Coopersol e Coopertec). Enxágue embalagens com água de reúso, mantenha papéis secos sem amassar, embale vidros quebrados em garrafa PET ou Tetra Pak e entregue em sacos plásticos nos dias do caminhão identificado do seu bairro.",
  },
  {
    pergunta: "Como denunciar um ponto de descarte irregular?",
    resposta:
      "Acesse a área Denúncia, envie uma foto do local e informe o endereço ou use seu GPS. A imagem é analisada pela IA e ajuda a combater o foco de lixo do bairro.",
  },
];

interface HomeFiltersState {
  bairro: string;
  material: string;
}

const HOME_FILTERS_OPTIONS = {
  version: 1,
  defaultValue: { bairro: "", material: "" } as HomeFiltersState,
  validate: (value: unknown): value is HomeFiltersState =>
    typeof value === "object" &&
    value !== null &&
    typeof (value as HomeFiltersState).bairro === "string" &&
    typeof (value as HomeFiltersState).material === "string",
};

function Home() {
  const [pontosColeta, setPontosColeta] = useState<PontoColeta[]>([]);
  const [carregandoPontos, setCarregandoPontos] = useState(true);
  const [erroPontos, setErroPontos] = useState<string | null>(null);
  const [bairros, setBairros] = useState<Bairro[]>([]);
  const [materiais, setMateriais] = useState<Material[]>([]);
  const [filters, setFilters] = usePersistedState<HomeFiltersState>(
    "home-filters",
    HOME_FILTERS_OPTIONS
  );
  const bairroSelecionado = filters.bairro;
  const materialSelecionado = filters.material;
  const setBairroSelecionado = (bairro: string) =>
    setFilters((prev) => ({ ...prev, bairro }));
  const setMaterialSelecionado = (material: string) =>
    setFilters((prev) => ({ ...prev, material }));
  const [pontoSelecionado, setPontoSelecionado] = useState<PontoColeta | null>(
    null
  );
  const [faqAberto, setFaqAberto] = useState<number>(0);

  useEffect(() => {
    let cancelled = false;
    bairroService
      .getBairros()
      .then((data) => {
        if (!cancelled) {
          setBairros(data);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setBairros([]);
        }
      });

    materialService
      .getMateriais()
      .then((data) => {
        if (!cancelled) {
          setMateriais(data);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setMateriais([]);
        }
      });

    return () => {
      cancelled = true;
    };
  }, []);

  function handleSelectBairro(bairroSlug: string) {
    setCarregandoPontos(true);
    setBairroSelecionado(bairroSlug);
  }

  function handleSelectMaterial(materialSlug: string) {
    setCarregandoPontos(true);
    setMaterialSelecionado(materialSlug);
  }

  useEffect(() => {
    let cancelled = false;

    pontoColetaService
      .getPontosColeta({
        bairro: bairroSelecionado,
        material: materialSelecionado,
      })
      .then((data) => {
        if (!cancelled) {
          setPontosColeta(data);
          setErroPontos(null);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setPontosColeta([]);
          setErroPontos("Não foi possível carregar os pontos de coleta.");
        }
      })
      .finally(() => {
        if (!cancelled) {
          setCarregandoPontos(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [bairroSelecionado, materialSelecionado]);

  const list = pontosColeta;
  const bairroAtivo = bairros.find((b) => b.slug === bairroSelecionado) ?? null;
  const materialAtivo =
    materiais.find((m) => m.id === materialSelecionado) ?? null;
  const guiasHref = materialAtivo
    ? `/guias?duvida=${encodeURIComponent(materialAtivo.titulo)}&material=${encodeURIComponent(materialAtivo.id)}`
    : "/guias";

  function limparFiltros() {
    setCarregandoPontos(true);
    setFilters({ bairro: "", material: "" });
  }

  return (
    <main className="home-editorial">

      <section aria-label="Apresentação" className="home-hero">
        <img
          src={pracaAviaoImg}
          alt=""
          aria-hidden="true"
          className="home-hero__bg"
        />

        <div className="home-hero__content">
          <h1 className="font-editorial text-5xl sm:text-6xl lg:text-7xl font-medium leading-[0.98] tracking-tight text-[#241d18]">
            Better Canoas
          </h1>

          <div className="flex flex-col items-start gap-3 pt-1">
            <div className="flex flex-wrap items-center gap-3">
              <a
                href="#encontre-local"
                className="inline-flex items-center gap-2.5 rounded-full bg-[#5e642c] px-6 py-3 text-sm font-semibold text-[#faf8f3] transition-colors hover:bg-[#4c5123]"
              >
                <span>Encontrar Ecoponto</span>
                <i className="fa-solid fa-arrow-right text-xs" aria-hidden="true" />
              </a>
              <Link
                to="/guias"
                className="inline-flex items-center gap-2 rounded-full border border-[#d5cebe] bg-[#faf8f3] px-5 py-3 text-sm font-semibold text-[#241d18] transition-colors hover:bg-[#ede7da]"
              >
                Explorar Guias
              </Link>
            </div>
            <Link
              to="/denuncia"
              className="inline-flex items-center gap-2 rounded-full border border-[#241d18] bg-[#241d18] px-5 py-3 text-sm font-semibold text-[#faf8f3] transition-colors hover:bg-[#3a3029]"
            >
              <i className="fa-solid fa-bullhorn text-xs" aria-hidden="true" />
              <span>Fazer Denúncia</span>
            </Link>
          </div>
        </div>
      </section>

      {/* Busca, Cards de Ecopontos e Mapa */}
      <section id="encontre-local" className="space-y-6">
        <div className="flex flex-wrap items-end justify-between gap-4 border-b border-[#e2dcce] pb-4">
          <h2 className="font-editorial text-3xl sm:text-4xl font-normal text-[#241d18]">
            Encontre um Local em Canoas
          </h2>
          <span className="rounded-full border border-[#e2dcce] bg-[#faf8f3] px-3.5 py-1 text-xs font-semibold text-[#241d18]">
            {list.length} {list.length === 1 ? "ponto" : "pontos"}
          </span>
        </div>

        <div id="home-container">
          <div id="busca-container">
            <div className="ui-panel rounded-2xl p-5 sm:p-6 space-y-4">
              <h3 className="font-editorial text-2xl font-normal text-[#241d18] flex items-center gap-2">
                <i
                  className="fa-solid fa-magnifying-glass text-base text-[#5e642c]"
                  aria-hidden="true"
                />
                Filtrar pontos
              </h3>
              <BarraBusca
                bairros={bairros}
                materiais={materiais}
                bairroSelecionado={bairroSelecionado}
                materialSelecionado={materialSelecionado}
                onSelectBairro={handleSelectBairro}
                onSelectMaterial={handleSelectMaterial}
              />
            </div>

            {carregandoPontos ? (
              <p className="ui-card rounded-2xl px-5 py-4 text-sm text-[#6b6257]">
                Carregando pontos de coleta...
              </p>
            ) : erroPontos ? (
              <p className="ui-card rounded-2xl px-5 py-4 text-sm text-[#8b261d]">
                {erroPontos}
              </p>
            ) : list.length === 0 ? (
              <div className="ui-card rounded-2xl p-5 sm:p-6 space-y-4">
                <div className="space-y-1">
                  <h4 className="font-editorial text-xl font-medium text-[#241d18] flex items-center gap-2">
                    <i
                      className="fa-solid fa-circle-info text-base text-[#5e642c]"
                      aria-hidden="true"
                    />
                    Nenhum ponto encontrado
                  </h4>
                  <p className="text-sm text-[#6b6257]">
                    {materialAtivo && bairroAtivo
                      ? `Não há pontos cadastrados em ${bairroAtivo.nome} para "${materialAtivo.titulo}".`
                      : materialAtivo
                        ? `Não encontramos ponto de coleta para "${materialAtivo.titulo}".`
                        : bairroAtivo
                          ? `Não há pontos de coleta cadastrados diretamente no bairro ${bairroAtivo.nome}.`
                          : "Nenhum ponto encontrado para os filtros selecionados."}
                  </p>
                </div>

                {materialAtivo ? (
                  <div className="rounded-xl border border-[#e2dcce] bg-[#f5f1e8] p-4 space-y-2.5 text-sm text-[#241d18]">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <span className="font-bold text-[#241d18]">
                        Resumo do descarte
                      </span>
                    </div>
                    <p className="leading-relaxed text-[#241d18]">
                      {materialAtivo.orientacao}
                    </p>
                    <div className="flex flex-wrap gap-x-4 gap-y-1 text-xs text-[#6b6257]">
                      <span>
                        <strong className="text-[#241d18]">Origem:</strong>{" "}
                        {materialAtivo.origem}
                      </span>
                      <span>
                        <strong className="text-[#241d18]">Composição:</strong>{" "}
                        {materialAtivo.composicao}
                      </span>
                    </div>
                  </div>
                ) : (
                  <div className="rounded-xl border border-[#e2dcce] bg-[#f5f1e8] p-4 space-y-2 text-sm text-[#241d18]">
                    <p className="font-bold text-[#5e642c]">
                      Resumo de descarte em Canoas
                    </p>
                    <ul className="space-y-1.5 text-xs sm:text-sm text-[#241d18] leading-relaxed">
                      <li>
                        <strong>Ecopontos:</strong> recebem entulho limpo, poda,
                        madeira, móveis, eletrônicos, óleo de cozinha e
                        recicláveis.
                      </li>
                      <li>
                        <strong>Coleta domiciliar:</strong> resíduos orgânicos
                        e recicláveis limpos seguem os dias da coleta no bairro.
                      </li>
                      <li>
                        <strong>Resíduos especiais:</strong> pilhas, lâmpadas,
                        medicamentos, tintas e animais mortos exigem logística
                        reversa ou recolhimento específico.
                      </li>
                    </ul>
                  </div>
                )}

                <div className="flex flex-wrap items-center gap-2.5 pt-1">
                  <Link
                    to={guiasHref}
                    className="inline-flex items-center gap-2 rounded-full bg-[#5e642c] px-4 py-2 text-xs sm:text-sm font-semibold text-[#faf8f3] transition-colors hover:bg-[#4c5123]"
                  >
                    <span>
                      {materialAtivo
                        ? "Ver guia completo do material"
                        : "Ir para os Guias de Descarte"}
                    </span>
                    <i
                      className="fa-solid fa-arrow-right text-xs"
                      aria-hidden="true"
                    />
                  </Link>
                  {!materialAtivo && (
                    <Link
                      to="/coleta"
                      className="inline-flex items-center gap-2 rounded-full border border-[#d5cebe] bg-[#faf8f3] px-4 py-2 text-xs sm:text-sm font-semibold text-[#241d18] transition-colors hover:bg-[#ede7da]"
                    >
                      Ver Coleta Domiciliar
                    </Link>
                  )}
                  <button
                    type="button"
                    onClick={limparFiltros}
                    className="inline-flex items-center gap-1.5 rounded-full border border-[#e2dcce] bg-transparent px-3.5 py-2 text-xs font-semibold text-[#6b6257] transition-colors hover:bg-[#ede7da] hover:text-[#241d18]"
                  >
                    Limpar filtros
                  </button>
                </div>
              </div>
            ) : (
              <div className="flex w-full overflow-x-auto snap-x snap-mandatory gap-4 pb-2 scrollbar scrollbar-thumb-custom-quaternary">
                {list.map((ponto) => (
                  <div key={ponto.id} className="snap-center shrink-0 w-72">
                    <CardPontoColeta
                      ponto={ponto}
                      onSaibaMais={setPontoSelecionado}
                    />
                  </div>
                ))}
              </div>
            )}
          </div>

          <Map pontosColeta={list} onSelectPonto={setPontoSelecionado} />
        </div>
      </section>

      {/* FAQ */}
      <section className="rounded-3xl border border-[#e2dcce] bg-[#faf8f3] p-6 sm:p-10">
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
          <div className="lg:col-span-4 space-y-4">
            <h2 className="font-editorial text-3xl sm:text-4xl font-normal text-[#241d18]">
              Dúvidas?
            </h2>
            <p className="text-sm text-[#6b6257] leading-relaxed">
              Respostas rápidas sobre o funcionamento dos Ecopontos, coleta domiciliar e denúncias.
            </p>
            <Link
              to="/guias"
              className="inline-flex items-center gap-2.5 rounded-full bg-[#5e642c] px-5 py-2.5 text-sm font-semibold text-[#faf8f3] transition-colors hover:bg-[#4c5123]"
            >
              <span>Consultar Guias</span>
              <i className="fa-solid fa-arrow-right text-xs" aria-hidden="true" />
            </Link>
          </div>

          <div className="lg:col-span-8 space-y-2.5">
            {FAQ_ITEMS.map((item, idx) => {
              const aberto = faqAberto === idx;
              return (
                <div
                  key={item.pergunta}
                  className={`rounded-2xl border transition-colors ${
                    aberto
                      ? "border-[#241d18] bg-[#241d18] text-[#faf8f3]"
                      : "border-[#e2dcce] bg-[#f5f1e8] text-[#241d18] hover:bg-[#ede7da]"
                  }`}
                >
                  <button
                    type="button"
                    aria-expanded={aberto}
                    onClick={() => setFaqAberto(aberto ? -1 : idx)}
                    className="flex w-full items-center justify-between gap-4 px-5 py-3.5 text-left text-sm sm:text-base font-semibold cursor-pointer"
                  >
                    <span>{item.pergunta}</span>
                    <span
                      className={`inline-flex h-7 w-7 shrink-0 items-center justify-center rounded-full text-xs ${
                        aberto
                          ? "bg-[#5e642c] text-[#faf8f3]"
                          : "bg-[#faf8f3] text-[#241d18] border border-[#e2dcce]"
                      }`}
                      aria-hidden="true"
                    >
                      <i
                        className={
                          aberto
                            ? "fa-solid fa-chevron-up"
                            : "fa-solid fa-chevron-down"
                        }
                      />
                    </span>
                  </button>
                  {aberto && (
                    <div className="px-5 pb-4 text-sm text-[#e9e4d9] leading-relaxed">
                      {item.resposta}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      </section>

      <PontoColetaModal
        ponto={pontoSelecionado}
        bairros={bairros}
        materiais={materiais}
        onClose={() => setPontoSelecionado(null)}
      />
    </main>
  );
}

export default Home;
