import { useCallback, useMemo, useRef, useState, type ChangeEvent } from "react";
import { useNavigate } from "react-router-dom";
import type { Bairro, Material } from "../types/index.ts";
import { ApiError } from "../services/api.ts";
import {
  materialIdentificationService,
  type MaterialIdentificacaoDTO,
} from "../services/materialIdentificationService.ts";
import AutocompleteField, {
  type AutocompleteOption,
} from "./AutocompleteField.tsx";
import {
  searchBairros,
  searchSimilarMaterials,
} from "../utils/materialSearch.ts";

const MAX_FILE_SIZE_BYTES = 15 * 1024 * 1024;

interface IBarraBuscaProps {
  bairros: Bairro[];
  materiais: Material[];
  bairroSelecionado: string;
  materialSelecionado: string;
  onSelectBairro: (bairroSlug: string) => void;
  onSelectMaterial: (materialId: string) => void;
}

function BarraBusca({
  bairros,
  materiais,
  bairroSelecionado,
  materialSelecionado,
  onSelectBairro,
  onSelectMaterial,
}: IBarraBuscaProps) {
  const navigate = useNavigate();
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const [analisandoFoto, setAnalisandoFoto] = useState(false);
  const [erroFoto, setErroFoto] = useState<string | null>(null);
  const [resultadoIa, setResultadoIa] =
    useState<MaterialIdentificacaoDTO | null>(null);

  const bairroOptions = useMemo<AutocompleteOption[]>(
    () =>
      bairros.map((bairro) => ({
        value: bairro.slug,
        label: bairro.nome,
        hint: bairro.regiao?.nome,
      })),
    [bairros]
  );

  const materialOptionsMap = useMemo(() => {
    const map = new Map<string, AutocompleteOption>();
    for (const material of materiais) {
      map.set(material.id, {
        value: material.id,
        label: material.titulo,
      });
    }
    return map;
  }, [materiais]);

  const materialOptions = useMemo(
    () => Array.from(materialOptionsMap.values()),
    [materialOptionsMap]
  );

  const filterBairros = useCallback(
    (query: string): AutocompleteOption[] =>
      searchBairros(bairros, query, bairros.length).map((bairro) => ({
        value: bairro.slug,
        label: bairro.nome,
        hint: bairro.regiao?.nome,
      })),
    [bairros]
  );

  const filterMateriais = useCallback(
    (query: string): AutocompleteOption[] =>
      searchSimilarMaterials(materiais, query, materiais.length)
        .map((m) => materialOptionsMap.get(m.id))
        .filter((opt): opt is AutocompleteOption => Boolean(opt)),
    [materiais, materialOptionsMap]
  );

  async function handleFileChange(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;

    setErroFoto(null);
    setResultadoIa(null);

    if (!file.type.startsWith("image/")) {
      setErroFoto("Selecione uma imagem válida (JPG, PNG ou WebP).");
      return;
    }

    if (file.size > MAX_FILE_SIZE_BYTES) {
      setErroFoto("A imagem excede o limite de 15 MB.");
      return;
    }

    setAnalisandoFoto(true);
    try {
      const response =
        await materialIdentificationService.identificarMaterial(file);
      setResultadoIa(response);

      if (response.identificado && response.materialSlug) {
        const existeNoCatalogo = materiais.some(
          (m) => m.id === response.materialSlug
        );
        if (existeNoCatalogo) {
          onSelectMaterial(response.materialSlug);
        }
      }
    } catch (err) {
      if (err instanceof ApiError) {
        setErroFoto(err.message);
      } else {
        setErroFoto(
          "Não foi possível analisar a foto agora. Tente selecionar o material manualmente."
        );
      }
    } finally {
      setAnalisandoFoto(false);
    }
  }

  function limparIdentificacao() {
    setResultadoIa(null);
    setErroFoto(null);
    onSelectMaterial("");
  }

  return (
    <div className="flex w-full flex-col gap-3.5">
      <AutocompleteField
        id="select-bairro"
        label="Bairro"
        placeholder="Todos os bairros (digite para buscar)"
        allLabel="Todos os bairros"
        value={bairroSelecionado}
        options={bairroOptions}
        filterOptions={filterBairros}
        onChange={onSelectBairro}
      />

      <AutocompleteField
        id="select-material"
        label="Tipo de material"
        placeholder="Todos os materiais (ex.: pilha, óleo, sofá)"
        allLabel="Todos os materiais"
        value={materialSelecionado}
        options={materialOptions}
        filterOptions={filterMateriais}
        onChange={(nextValue) => {
          setResultadoIa(null);
          setErroFoto(null);
          onSelectMaterial(nextValue);
        }}
        renderEmpty={(query) => (
          <button
            type="button"
            onMouseDown={(e) => {
              e.preventDefault();
              navigate(`/guias?duvida=${encodeURIComponent(query)}`);
            }}
            className="inline-flex items-center gap-1.5 font-semibold text-[#5e642c] hover:underline cursor-pointer"
          >
            <span>Consultar &ldquo;{query}&rdquo; nos Guias</span>
            <i
              className="fa-solid fa-arrow-right text-[10px]"
              aria-hidden="true"
            />
          </button>
        )}
      />

      <div className="pt-1 border-t border-[#e2dcce] space-y-2.5">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <span className="text-xs font-semibold uppercase tracking-wider text-[#6b6257]">
            Ou identifique pela foto
          </span>
          {resultadoIa && (
            <button
              type="button"
              onClick={limparIdentificacao}
              className="text-xs font-semibold text-[#5e642c] hover:underline cursor-pointer"
            >
              Limpar filtro
            </button>
          )}
        </div>

        <input
          ref={fileInputRef}
          type="file"
          accept="image/*"
          onChange={handleFileChange}
          className="hidden"
          aria-label="Enviar foto do resíduo para identificar o material"
        />

        <button
          type="button"
          disabled={analisandoFoto}
          onClick={() => fileInputRef.current?.click()}
          className="flex w-full items-center justify-center gap-2 rounded-xl border border-dashed border-[#c5beae] bg-[#f5f1e8] px-4 py-2.5 text-sm font-semibold text-[#241d18] transition-colors hover:border-[#5e642c] hover:bg-[#ede7da] disabled:opacity-60 cursor-pointer"
        >
          <i
            className={
              analisandoFoto
                ? "fa-solid fa-spinner fa-spin text-[#5e642c]"
                : "fa-solid fa-camera text-[#5e642c]"
            }
            aria-hidden="true"
          />
          <span>
            {analisandoFoto
              ? "Identificando material..."
              : "Enviar foto do resíduo (IA)"}
          </span>
        </button>

        {erroFoto && (
          <p
            role="alert"
            className="rounded-xl border border-[#991b1b]/30 bg-[#fee2e2] px-3 py-2 text-xs text-[#7f1d1d]"
          >
            {erroFoto}
          </p>
        )}

        {resultadoIa && (
          <div
            role="status"
            className={`rounded-xl border px-3 py-2.5 text-xs space-y-1 ${
              resultadoIa.identificado
                ? "border-[#5e642c]/35 bg-[#eef2e2] text-[#241d18]"
                : "border-[#d97706]/35 bg-[#fef3c7] text-[#78350f]"
            }`}
          >
            <p className="font-semibold">
              {resultadoIa.identificado
                ? `Identificado: ${resultadoIa.categoria ?? "Material"}`
                : "Não foi possível identificar o material"}
            </p>
            {resultadoIa.justificativa && <p>{resultadoIa.justificativa}</p>}
          </div>
        )}
      </div>
    </div>
  );
}

export default BarraBusca;
