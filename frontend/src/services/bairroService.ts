import { apiFetch } from "./api";
import type { Bairro } from "../types";

export const bairroService = {
  async getBairros(): Promise<Bairro[]> {
    return apiFetch<Bairro[]>("/api/v1/bairros", {
      method: "GET",
    });
  },

  async getBairroBySlug(slug: string): Promise<Bairro> {
    return apiFetch<Bairro>(`/api/v1/bairros/${slug}`, {
      method: "GET",
    });
  },
};
