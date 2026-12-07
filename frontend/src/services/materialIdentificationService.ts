import { apiFetch } from "./api";

export interface MaterialIdentificacaoDTO {
  identificado: boolean;
  materialSlug: string | null;
  categoria: string | null;
  justificativa: string | null;
}

export const materialIdentificationService = {
  async identificarMaterial(imagem: File): Promise<MaterialIdentificacaoDTO> {
    const formData = new FormData();
    formData.append("imagem", imagem);

    return apiFetch<MaterialIdentificacaoDTO>(
      "/api/v1/pontos-coleta/identificar-material",
      {
        method: "POST",
        body: formData,
      }
    );
  },
};
