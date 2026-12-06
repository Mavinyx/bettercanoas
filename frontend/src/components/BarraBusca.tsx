import type { Bairro } from "../types/index.ts";
import MateriaisData from "../data/materiais.json";
import type { Material } from "../types/index";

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
          onChange={(e) => onSelectMaterial(e.target.value)}
        >
          <option value="">Todos os materiais</option>
          {materiaisData.map((material) => (
            <option key={material.id} value={material.id}>
              {material.titulo}
            </option>
          ))}
        </select>
      </div>
    </div>
  );
}

export default BarraBusca;
