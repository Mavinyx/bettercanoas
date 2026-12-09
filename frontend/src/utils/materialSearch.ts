import Fuse, { type IFuseOptions } from "fuse.js";
import type { Bairro, Material } from "../types";

export function normalizeText(value: string): string {
  return value
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLowerCase()
    .trim();
}

const FUSE_OPTIONS: IFuseOptions<Material> = {
  includeScore: true,
  ignoreLocation: true,
  threshold: 0.4,
  minMatchCharLength: 2,
  getFn: (obj, path) => {
    const raw = Fuse.config.getFn(obj, path);
    if (Array.isArray(raw)) {
      return raw.map((item) =>
        typeof item === "string" ? normalizeText(item) : item
      );
    }
    if (typeof raw === "string") {
      return normalizeText(raw);
    }
    return raw;
  },
  keys: [
    { name: "keywords", weight: 0.4 },
    { name: "titulo", weight: 0.3 },
    { name: "origem", weight: 0.1 },
    { name: "composicao", weight: 0.1 },
    { name: "orientacao", weight: 0.05 },
    { name: "corLixeira", weight: 0.05 },
  ],
};

const fuseCache = new WeakMap<Material[], Fuse<Material>>();

function getFuseInstance(materiais: Material[]): Fuse<Material> {
  const cached = fuseCache.get(materiais);
  if (cached) {
    return cached;
  }
  const instance = new Fuse(materiais, FUSE_OPTIONS);
  fuseCache.set(materiais, instance);
  return instance;
}

export function searchSimilarMaterials(
  materiais: Material[],
  query: string,
  limit = 5
): Material[] {
  const normalizedQuery = normalizeText(query);
  if (!normalizedQuery) {
    return [];
  }

  const fuse = getFuseInstance(materiais);
  return fuse
    .search(normalizedQuery, { limit })
    .map((result) => result.item);
}

const BAIRRO_FUSE_OPTIONS: IFuseOptions<Bairro> = {
  includeScore: true,
  ignoreLocation: true,
  threshold: 0.35,
  minMatchCharLength: 1,
  getFn: (obj, path) => {
    const raw = Fuse.config.getFn(obj, path);
    return typeof raw === "string" ? normalizeText(raw) : raw;
  },
  keys: [
    { name: "nome", weight: 0.8 },
    { name: "regiao.nome", weight: 0.2 },
  ],
};

const bairroFuseCache = new WeakMap<Bairro[], Fuse<Bairro>>();

export function searchBairros(
  bairros: Bairro[],
  query: string,
  limit = bairros.length
): Bairro[] {
  const normalizedQuery = normalizeText(query);
  if (!normalizedQuery) {
    return bairros;
  }

  let fuse = bairroFuseCache.get(bairros);
  if (!fuse) {
    fuse = new Fuse(bairros, BAIRRO_FUSE_OPTIONS);
    bairroFuseCache.set(bairros, fuse);
  }

  return fuse
    .search(normalizedQuery, { limit })
    .map((result) => result.item);
}

export interface CorLixeiraOption {
  cor: string;
  corHex: string;
  count: number;
}

export function getCoresDisponiveis(materiais: Material[]): CorLixeiraOption[] {
  const map = new Map<string, CorLixeiraOption>();

  for (const material of materiais) {
    const existing = map.get(material.corLixeira);
    if (existing) {
      existing.count += 1;
    } else {
      map.set(material.corLixeira, {
        cor: material.corLixeira,
        corHex: material.corHex,
        count: 1,
      });
    }
  }

  return Array.from(map.values());
}
