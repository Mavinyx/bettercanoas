import type { Bairro, Material } from "../types/index.ts";

const ecopontoImagens = import.meta.glob<string>("../assets/ecopontos/*", {
  eager: true,
  query: "?url",
  import: "default",
});

export function getPontoImagemUrl(urlImg: string): string | undefined {
  return ecopontoImagens[urlImg];
}

export function getMaterialTitulo(
  materialId: string,
  materiais: Material[] = []
): string {
  return materiais.find((m) => m.id === materialId)?.titulo ?? materialId;
}

export function getBairroNome(bairroSlug: string, bairros: Bairro[] = []): string {
  return bairros.find((b) => b.slug === bairroSlug)?.nome ?? bairroSlug;
}
