import type { Bairro } from "../types/index.ts";
import materiaisData from "../data/materiais.json";

const ecopontoImagens = import.meta.glob<string>("../assets/ecopontos/*", {
  eager: true,
  query: "?url",
  import: "default",
});

const materialTitleById = new Map<string, string>(
  materiaisData.map((m) => [m.id, m.titulo])
);

export function getPontoImagemUrl(urlImg: string): string | undefined {
  return ecopontoImagens[urlImg];
}

export function getMaterialTitulo(materialId: string): string {
  return materialTitleById.get(materialId) ?? materialId;
}

export function getBairroNome(bairroSlug: string, bairros: Bairro[] = []): string {
  return bairros.find((b) => b.slug === bairroSlug)?.nome ?? bairroSlug;
}
