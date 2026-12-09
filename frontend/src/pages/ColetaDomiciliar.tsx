import { useEffect, useMemo, useState } from "react";
import type { Bairro, Material, PontoColeta, TipoColeta } from "../types/index.ts";
import { bairroService } from "../services/bairroService.ts";
import { materialService } from "../services/materialService.ts";
import CardColetaDom from "../components/CardColetaDom.tsx";
import Map from "../components/Map.tsx";
import PontoColetaModal from "../components/PontoColetaModal.tsx";
import {
  COMO_DESCARTAR_SELETIVA,
  COOPERATIVAS_PONTOS,
} from "../data/cooperativas.ts";
import { usePersistedState } from "../hooks/usePersistedState.ts";
import "../css/pages/coleta-domiciliar.css";

interface ColetaPrefsState {
  busca: string;
  tipoColeta: TipoColeta;
}

interface TipoColetaInfo {
  titulo: string;
  resumo: string;
  aceita: string;
  naoAceita: string;
}

const COLETA_DESCRICOES: Record<TipoColeta, TipoColetaInfo> = {
  seletiva: {
    titulo: "Sobre a Coleta Seletiva (Prefeitura de Canoas)",
    resumo:
      "Recolhimento porta a porta dos resíduos secos recicláveis separados na fonte (Leis nº 12.305/2010 e nº 5.485/2010) e encaminhados às cooperativas parceiras.",
    aceita:
      "Plásticos e PET, papéis/papelão secos sem amassar, vidros (cortantes embalados), metais e sucatas (ferro, cobre, arame), Tetra Pak, óleo de cozinha em PET fechada e isopor limpo.",
    naoAceita:
      "Resíduos orgânicos (restos de comida) e lixo da coleta convencional — misturar contamina o material e impede a coleta pelas cooperativas.",
  },
  organica: {
    titulo: "Sobre a Coleta Orgânica",
    resumo:
      "Recolhimento domiciliar regular destinado aos resíduos orgânicos e rejeitos comuns do dia a dia.",
    aceita:
      "Restos de alimentos, cascas de frutas e legumes, borra de café, folhas e rejeitos sanitários.",
    naoAceita:
      "Recicláveis secos da coleta seletiva, pilhas, baterias, lâmpadas, eletrônicos, óleo de cozinha ou entulho.",
  },
};

const COLETA_PREFS_OPTIONS = {
  version: 1,
  defaultValue: { busca: "", tipoColeta: "seletiva" } as ColetaPrefsState,
  validate: (value: unknown): value is ColetaPrefsState =>
    typeof value === "object" &&
    value !== null &&
    typeof (value as ColetaPrefsState).busca === "string" &&
    ((value as ColetaPrefsState).tipoColeta === "seletiva" ||
      (value as ColetaPrefsState).tipoColeta === "organica"),
};

export default function ColetaDomiciliar() {
  const [bairros, setBairros] = useState<Bairro[]>([]);
  const [materiais, setMateriais] = useState<Material[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [pontoSelecionado, setPontoSelecionado] = useState<PontoColeta | null>(
    null
  );

  const [prefs, setPrefs] = usePersistedState<ColetaPrefsState>(
    "coleta-prefs",
    COLETA_PREFS_OPTIONS
  );
  const busca = prefs.busca;
  const setBusca = (value: string) =>
    setPrefs((prev) => ({ ...prev, busca: value }));
  const [sugestoes, setSugestoes] = useState(false);

  useEffect(() => {
    let cancelled = false;

    bairroService
      .getBairros()
      .then((data) => {
        if (!cancelled) {
          setBairros(data);
          setErro(null);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setErro(
            "Não foi possível carregar os horários de coleta dos bairros."
          );
        }
      })
      .finally(() => {
        if (!cancelled) {
          setCarregando(false);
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

  const tipoColeta = prefs.tipoColeta;
  const setTipoColeta = (value: TipoColeta) =>
    setPrefs((prev) => ({ ...prev, tipoColeta: value }));
  const descricaoAtual = COLETA_DESCRICOES[tipoColeta];

  const bairrosFiltrados = useMemo(
    () =>
      bairros.filter((bairro) =>
        bairro.nome.toLowerCase().includes(busca.toLowerCase())
      ),
    [bairros, busca]
  );

  const { cooperativasExibidas, usandoFallbackMapa } = useMemo(() => {
    if (!busca.trim() || bairrosFiltrados.length === 0) {
      return { cooperativasExibidas: COOPERATIVAS_PONTOS, usandoFallbackMapa: false };
    }
    const slugsFiltrados = new Set(bairrosFiltrados.map((b) => b.slug));
    const nomesFiltrados = new Set(
      bairrosFiltrados.map((b) => b.nome.toLowerCase())
    );
    const correspondentes = COOPERATIVAS_PONTOS.filter(
      (ponto) =>
        nomesFiltrados.has(ponto.bairro.toLowerCase()) ||
        ponto.bairrosProximos.some((slug) => slugsFiltrados.has(slug))
    );
    if (correspondentes.length > 0) {
      return { cooperativasExibidas: correspondentes, usandoFallbackMapa: false };
    }
    return { cooperativasExibidas: COOPERATIVAS_PONTOS, usandoFallbackMapa: true };
  }, [bairrosFiltrados, busca]);

  const [bairroSelecionado, setBairro] = useState<Bairro | null>(null);
  const turnosSelecionados = bairroSelecionado
    ? tipoColeta === "seletiva"
      ? bairroSelecionado.turnoSeletiva
      : bairroSelecionado.turnoOrganica
    : null;

  return (
    <main className="coleta-page-shell">
      <div className="coleta-page">
        <section className="coleta-info ui-panel rounded-box p-6">
          <div className="flex flex-col gap-2 items-center text-center text-custom-primary">
            <i
              className="fa-solid fa-truck text-3xl font-bold"
              aria-hidden="true"
            ></i>
            <h1 className="text-3xl font-bold">
              Coleta {tipoColeta === "seletiva" ? "Seletiva" : "Orgânica"}
            </h1>
            <p className="text-sm text-custom-quinary">
              Consulte os horários oficiais do recolhimento domiciliar e seletivo
              no seu bairro!
            </p>
            {tipoColeta === "seletiva" && (
              <a
                href="#cooperativas-responsaveis"
                className="mt-1 inline-flex items-center gap-2 rounded-full border border-[#d5cebe] bg-[#f5f1e8] px-4 py-1.5 text-xs font-semibold text-[#241d18] transition-colors hover:bg-[#ede7da]"
              >
                <i
                  className="fa-solid fa-people-carry-box text-[#5e642c]"
                  aria-hidden="true"
                />
                <span>Ver cooperativas responsáveis</span>
                <i className="fa-solid fa-arrow-down text-[10px]" aria-hidden="true" />
              </a>
            )}
          </div>

          <label
            htmlFor="tipo-coleta"
            className="text-sm font-semibold text-[#8f3f31]"
          >
            Tipo de coleta
          </label>
          <select
            id="tipo-coleta"
            value={tipoColeta}
            onChange={(event) =>
              setTipoColeta(
                event.target.value === "organica" ? "organica" : "seletiva"
              )
            }
            className="select border-[#d98472] bg-[#f9dcd4] font-medium text-[#4a1f18] shadow-xs transition-colors hover:bg-[#f4cec4] focus:border-[#b85e50] focus:bg-[#fdf0ec] focus:outline-[#b85e50]"
          >
            <option value="seletiva">Coleta seletiva</option>
            <option value="organica">Lixo orgânico</option>
          </select>

          <div className="rounded-2xl border border-[#e2dcce] bg-[#f5f1e8] p-3.5 text-xs text-[#241d18] space-y-1.5">
            <p className="font-bold text-[#5e642c]">{descricaoAtual.titulo}</p>
            <p className="leading-relaxed text-[#4a4238]">
              {descricaoAtual.resumo}
            </p>
            <p className="leading-relaxed">
              <strong className="text-[#2d5a27]">Vai aqui:</strong>{" "}
              {descricaoAtual.aceita}
            </p>
            <p className="leading-relaxed">
              <strong className="text-[#8b261d]">Não vai aqui:</strong>{" "}
              {descricaoAtual.naoAceita}
            </p>
          </div>

          <div className="relative w-full">
            <input
              type="text"
              placeholder="Digite o nome do seu Bairro"
              value={busca}
              onChange={(event) => setBusca(event.target.value)}
              onFocus={() => setSugestoes(true)}
              className="input input-bordered w-full border-[#d49e72] bg-[#faecdc] text-custom-quinary placeholder:text-[#6e452d] transition-colors focus:border-[#9e5438] focus:bg-[#fdf7f0] focus:outline-none"
            />

            {sugestoes && busca.trim() !== "" && (
              <ul className="absolute left-0 top-full z-20 mt-2 max-h-56 w-full overflow-y-auto rounded-box border border-[#c5cec7] bg-white p-1 shadow-xl">
                {bairrosFiltrados.length > 0 ? (
                  bairrosFiltrados.map((bairro) => (
                    <li key={bairro.slug}>
                      <button
                        type="button"
                        onClick={() => {
                          setBusca(bairro.nome);
                          setSugestoes(false);
                        }}
                        className="w-full rounded-md px-3 py-2 text-left text-sm text-custom-quinary transition-colors hover:bg-custom-secondary/70"
                      >
                        <i className="fa-solid fa-location-dot mr-2 text-custom-primary"></i>
                        {bairro.nome}
                      </button>
                    </li>
                  ))
                ) : (
                  <li className="px-3 py-2 text-sm text-custom-quinary">
                    Nenhum bairro encontrado
                  </li>
                )}
              </ul>
            )}
          </div>

          <div className="mt-4 flex flex-col gap-3">
            <p className="inline-flex items-center gap-2 rounded-full border border-amber-300 bg-amber-100 px-3 py-2 font-semibold text-amber-950">
              <i className="fa-solid fa-sun" aria-hidden="true"></i>Turno Diurno
              <span className="ml-auto rounded-full bg-amber-300 px-2.5 py-0.5 text-sm font-bold text-amber-950">
                07:00 às 15:20
              </span>
            </p>
            <p className="inline-flex items-center gap-2 rounded-full border border-[#172c48] bg-[#1e3a5f] px-3 py-2 font-semibold text-white">
              <i className="fa-solid fa-moon" aria-hidden="true"></i>Turno
              Noturno
              <span className="ml-auto rounded-full bg-[#0f223a] px-2.5 py-0.5 text-sm font-bold text-white">
                16:00 às 00:20
              </span>
            </p>
          </div>
        </section>

        <div className="coleta-bairros-grid rounded-box p-2">
          {carregando ? (
            <p className="col-span-full self-start rounded-box border border-[#c5cec7] bg-white px-4 py-3 font-medium text-custom-quinary shadow-sm">
              Carregando bairros...
            </p>
          ) : erro ? (
            <p className="col-span-full self-start rounded-box border border-[#d98472] bg-white px-4 py-3 font-medium text-[#8f3f31] shadow-sm">
              {erro}
            </p>
          ) : bairrosFiltrados.length > 0 ? (
            bairrosFiltrados.map((bairro) => (
              <CardColetaDom
                key={bairro.slug}
                bairro={bairro}
                tipoColeta={tipoColeta}
                onSelecionar={setBairro}
              />
            ))
          ) : (
            <p className="col-span-full self-start rounded-box border border-[#c5cec7] bg-white px-4 py-3 font-medium text-custom-quinary shadow-sm">
              Nenhum bairro encontrado.
            </p>
          )}
        </div>
      </div>

      {tipoColeta === "seletiva" && (
        <>
          {/* Mapa das Cooperativas Parceiras da Coleta Seletiva */}
          <section
            id="cooperativas-responsaveis"
            aria-labelledby="coleta-mapa-titulo"
            className="ui-panel rounded-3xl p-5 sm:p-7 space-y-4 scroll-mt-24"
          >
        <div className="flex flex-wrap items-end justify-between gap-3 border-b border-[#e2dcce] pb-3">
          <div>
            <h2
              id="coleta-mapa-titulo"
              className="font-editorial text-2xl sm:text-3xl font-normal text-[#241d18]"
            >
              Mapa de Cooperativas Parceiras da Coleta Seletiva
            </h2>
            <p className="text-sm text-[#6b6257] mt-1">
              Localização das cooperativas que realizam a coleta seletiva e a
              triagem de materiais recicláveis em Canoas. Clique em um pino para
              ver o endereço e os detalhes.
            </p>
          </div>
          <span className="rounded-full border border-[#e2dcce] bg-[#f5f1e8] px-3.5 py-1 text-xs font-semibold text-[#241d18]">
            {cooperativasExibidas.length}{" "}
            {cooperativasExibidas.length === 1
              ? "cooperativa"
              : "cooperativas"}
          </span>
        </div>

        {usandoFallbackMapa && (
          <p className="rounded-2xl border border-[#e2dcce] bg-[#f5f1e8] px-4 py-2.5 text-xs text-[#4a4238]">
            Nenhuma cooperativa sediada exatamente no filtro digitado; exibindo
            todas as cooperativas parceiras em Canoas.
          </p>
        )}

        <Map
          pontosColeta={cooperativasExibidas}
          onSelectPonto={setPontoSelecionado}
        />
      </section>

      {/* Informações de como fazer o descarte para a coleta seletiva */}
      <section
        aria-labelledby="coleta-descarte-titulo"
        className="ui-panel rounded-3xl p-5 sm:p-7 space-y-5"
      >
        <div className="flex flex-wrap items-end justify-between gap-3 border-b border-[#e2dcce] pb-3">
          <div>
            <h2
              id="coleta-descarte-titulo"
              className="font-editorial text-2xl sm:text-3xl font-normal text-[#241d18]"
            >
              Como Fazer o Descarte na Coleta Seletiva
            </h2>
            <p className="text-sm text-[#6b6257] mt-1">
              Orientações oficiais da Prefeitura de Canoas para preparar seus
              recicláveis e facilitar o trabalho das cooperativas.
            </p>
          </div>
          <a
            href="https://canoas.rs.gov.br/servicos/coletaseletiva/"
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex items-center gap-2 rounded-full border border-[#d5cebe] bg-[#f5f1e8] px-4 py-1.5 text-xs font-semibold text-[#241d18] transition-colors hover:bg-[#ede7da]"
          >
            <span>Fonte: Prefeitura de Canoas</span>
            <i
              className="fa-solid fa-arrow-up-right-from-square text-[11px]"
              aria-hidden="true"
            />
          </a>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-start">
          <div className="lg:col-span-8 rounded-2xl border border-[#e2dcce] bg-[#f5f1e8] p-4 sm:p-5 space-y-3">
            <h3 className="font-bold text-sm uppercase tracking-wider text-[#5e642c] flex items-center gap-2">
              <i className="fa-solid fa-list-check" aria-hidden="true" />
              Passo a passo para separar e descartar
            </h3>
            <ul className="space-y-2 text-xs sm:text-sm text-[#241d18] list-disc pl-4">
              {COMO_DESCARTAR_SELETIVA.map((dica) => (
                <li key={dica} className="leading-relaxed">
                  {dica}
                </li>
              ))}
            </ul>
          </div>

          <div className="lg:col-span-4 rounded-2xl border border-[#e2dcce] bg-[#faf8f3] p-4 sm:p-5 text-xs sm:text-sm text-[#4a4238] space-y-2">
            <h3 className="font-bold text-[#241d18]">
              Condomínios e atendimento oficial
            </h3>
            <p className="leading-relaxed">
              Condomínios com contêineres identificados, separação correta sem
              resíduos orgânicos e responsável pelo acompanhamento podem
              solicitar vistoria à Diretoria de Saneamento, Resíduos e Coleta
              Seletiva (DRSC / SMMA) pelo e-mail{" "}
              <strong className="text-[#241d18]">
                sac.coleta@canoas.rs.gov.br
              </strong>
              .
            </p>
            <p className="leading-relaxed">
              Central de Atendimento ao Cidadão:{" "}
              <strong className="text-[#241d18]">0800-5101234</strong>.
            </p>
          </div>
        </div>
      </section>
        </>
      )}

      <dialog open={Boolean(bairroSelecionado)} className="modal">
        <div className="modal-box relative border border-[#c5cec7] bg-white text-custom-quinary shadow-xl">
          <button
            type="button"
            onClick={() => setBairro(null)}
            className="btn btn-sm btn-circle btn-ghost absolute right-2 top-2 text-custom-quinary"
            aria-label="Fechar diálogo"
          >
            x
          </button>
          <h2 className="mb-4 text-2xl font-bold text-custom-primary">
            Turnos de coleta: {bairroSelecionado?.nome}
          </h2>
          <div className="space-y-3">
            {turnosSelecionados &&
            Object.entries(turnosSelecionados).length > 0 ? (
              Object.entries(turnosSelecionados).map(([dia, turnos]) => (
                <div
                  key={dia}
                  className="flex items-center justify-between gap-4 border-b border-custom-secondary py-2 last:border-b-0"
                >
                  <span className="font-semibold text-custom-primary">
                    {dia}
                  </span>
                  <div className="flex flex-wrap justify-end gap-2">
                    {turnos.map((turno) => (
                      <span
                        key={turno}
                        className="badge badge-outline border-custom-primary text-custom-primary"
                      >
                        {turno}
                      </span>
                    ))}
                  </div>
                </div>
              ))
            ) : (
              <p className="text-custom-quinary">
                Não há turnos cadastrados para este tipo de coleta.
              </p>
            )}
          </div>
        </div>
      </dialog>

      <PontoColetaModal
        ponto={pontoSelecionado}
        bairros={bairros}
        materiais={materiais}
        onClose={() => setPontoSelecionado(null)}
      />
    </main>
  );
}
