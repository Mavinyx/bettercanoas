import { useRef, useState, type ChangeEvent } from "react";
import type { Bairro, Material } from "../types/index.ts";
import MateriaisData from "../data/materiais.json";
import { ApiError } from "../services/api.ts";
import {
  materialIdentificationService,
  type MaterialIdentificacaoDTO,
} from "../services/materialIdentificationService.ts";

const MAX_FILE_SIZE_BYTES = 15 * 1024 * 1024;

interface IBarraBuscaProps {
  bairros: Bairro[];
  bairroSelecionado: string;
  materialSelecionado: string;
  onSelectBairro: (bairroSlug: string) => void;
  onSelectMaterial: (materialId: string) => void;
}

const EDITORIAL_SELECT_CLASS =
  "select w-full rounded-xl border-[#d5cebe] bg-[#f5f1e8] text-sm sm:text-base font-medium text-[#241d18] transition-colors hover:bg-[#ede7da] focus:border-[#5e642c] focus:bg-[#faf8f3] focus:outline-none";

function BarraBusca({
  bairros,
  bairroSelecionado,
  materialSelecionado,
  onSelectBairro,
  onSelectMaterial,
}: IBarraBuscaProps) {
  const materiaisData: Material[] = MateriaisData as Material[];
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const [analisandoFoto, setAnalisandoFoto] = useState(false);
  const [erroFoto, setErroFoto] = useState<string | null>(null);
  const [resultadoIa, setResultadoIa] =
    useState<MaterialIdentificacaoDTO | null>(null);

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
        const existeNoCatalogo = materiaisData.some(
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
      <div className="w-full min-w-0">
        <label
          htmlFor="select-bairro"
          className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
        >
          Bairro
        </label>
        <select
          id="select-bairro"
          className={EDITORIAL_SELECT_CLASS}
          value={bairroSelecionado}
          onChange={(e) => onSelectBairro(e.target.value)}
        >
          <option value="">Todos os bairros</option>
          {bairros.map((bairro) => (
            <option key={bairro.slug} value={bairro.slug}>
              {bairro.nome}
            </option>
          ))}
        </select>
      </div>

      <div className="w-full min-w-0">
        <label
          htmlFor="select-material"
          className="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-[#6b6257]"
        >
          Tipo de material
        </label>
        <select
          id="select-material"
          className={EDITORIAL_SELECT_CLASS}
          value={materialSelecionado}
          onChange={(e) => {
            setResultadoIa(null);
            setErroFoto(null);
            onSelectMaterial(e.target.value);
          }}
        >
          <option value="">Todos os materiais</option>
          {materiaisData.map((material) => (
            <option key={material.id} value={material.id}>
              {material.titulo}
            </option>
          ))}
        </select>
      </div>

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
