import bairrosData from "../data/bairros.json";
import materiaisData from "../data/materiais.json";

const ecopontoImagens = import.meta.glob<string>("../assets/ecopontos/*", {
  eager: true,
  query: "?url",
  import: "default",
});

const materialTitleById = new Map<string, string>(
  materiaisData.map((m) => [m.id, m.titulo])
);

const bairroNameById = new Map<string, string>(
  bairrosData.map((b) => [b.id, b.nome])
);

export function getPontoImagemUrl(urlImg: string): string | undefined {
  return ecopontoImagens[urlImg];
}

export function getMaterialTitulo(materialId: string): string {
  return materialTitleById.get(materialId) ?? materialId;
}

export function getBairroNome(bairroId: string): string {
  return bairroNameById.get(bairroId) ?? bairroId;
}
