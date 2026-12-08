import { apiFetch } from "./api";
import type { Material, MaterialDTO } from "../types";

function mapMaterialDto(dto: MaterialDTO): Material {
  return {
    id: dto.slug,
    titulo: dto.nome,
    keywords: dto.palavrasChave ?? [],
    origem: dto.origem,
    composicao: dto.composicao,
    corLixeira: dto.corLixeira,
    corHex: dto.corHex,
    orientacao: dto.orientacao,
    urlImg: dto.urlImagem ?? undefined,
  };
}

export const materialService = {
  async getMateriais(): Promise<Material[]> {
    const data = await apiFetch<MaterialDTO[]>("/api/v1/materiais", {
      method: "GET",
    });

    return data.map(mapMaterialDto);
  },

  async getMaterialBySlug(slug: string): Promise<Material> {
    const data = await apiFetch<MaterialDTO>(
      `/api/v1/materiais/${encodeURIComponent(slug)}`,
      {
        method: "GET",
      }
    );

    return mapMaterialDto(data);
  },
};
