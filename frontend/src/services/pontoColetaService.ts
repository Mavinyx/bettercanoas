import { apiFetch } from "./api";
import type { PontoColeta, PontoColetaDTO } from "../types";

export interface PontoColetaFiltros {
  bairro?: string;
  material?: string;
}

function mapPontoColetaDto(dto: PontoColetaDTO): PontoColeta {
  return {
    id: dto.slug,
    nome: dto.nome,
    endereco: dto.endereco,
    bairro: dto.bairro?.nome ?? "",
    bairrosProximos: dto.bairrosProximos ?? [],
    materiaisAceitos: dto.materiaisAceitos ?? [],
    horarioFuncionamento: dto.horario,
    latitude: dto.latitude,
    longitude: dto.longitude,
    urlImg: dto.urlImagem ?? "",
    observacoes: dto.observacoes,
    contato: dto.contato,
  };
}

export const pontoColetaService = {
  async getPontosColeta(filtros?: PontoColetaFiltros): Promise<PontoColeta[]> {
    const params = new URLSearchParams();
    if (filtros?.bairro?.trim()) {
      params.set("bairro", filtros.bairro.trim());
    }
    if (filtros?.material?.trim()) {
      params.set("material", filtros.material.trim());
    }

    const query = params.toString();
    const path = query
      ? `/api/v1/pontos-coleta?${query}`
      : "/api/v1/pontos-coleta";

    const data = await apiFetch<PontoColetaDTO[]>(path, {
      method: "GET",
    });

    return data.map(mapPontoColetaDto);
  },

  async getPontoColetaBySlug(slug: string): Promise<PontoColeta> {
    const data = await apiFetch<PontoColetaDTO>(
      `/api/v1/pontos-coleta/${encodeURIComponent(slug)}`,
      {
        method: "GET",
      }
    );

    return mapPontoColetaDto(data);
  },
};
