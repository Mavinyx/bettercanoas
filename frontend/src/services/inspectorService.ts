import { apiFetch } from "./api";
import type {
  InspectorMapItem,
  InspectorReportDetail,
  InspectorReportFilters,
  InspectorReportSummary,
  PageResponse,
} from "../types/inspector";

const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

function buildQueryParams(
  filters: InspectorReportFilters,
  extra?: Record<string, string | number>
): string {
  const params = new URLSearchParams();

  if (filters.status) params.set("status", filters.status);
  if (filters.bairroId) params.set("bairroId", filters.bairroId);
  if (filters.categoria) params.set("categoria", filters.categoria);
  if (filters.severidade) params.set("severidade", filters.severidade);
  if (filters.dataInicio) params.set("dataInicio", filters.dataInicio);
  if (filters.dataFim) params.set("dataFim", filters.dataFim);

  if (extra) {
    Object.entries(extra).forEach(([key, value]) => {
      params.set(key, String(value));
    });
  }

  const query = params.toString();
  return query ? `?${query}` : "";
}

export const inspectorService = {
  async getMapReports(
    filters: InspectorReportFilters = {}
  ): Promise<InspectorMapItem[]> {
    const query = buildQueryParams(filters);
    return apiFetch<InspectorMapItem[]>(`/api/v1/inspector/map${query}`, {
      method: "GET",
    });
  },

  async getReports(
    filters: InspectorReportFilters = {},
    page = 0,
    size = 15
  ): Promise<PageResponse<InspectorReportSummary>> {
    const query = buildQueryParams(filters, { page, size });
    return apiFetch<PageResponse<InspectorReportSummary>>(
      `/api/v1/inspector/reports${query}`,
      {
        method: "GET",
      }
    );
  },

  async getReportDetail(id: number): Promise<InspectorReportDetail> {
    return apiFetch<InspectorReportDetail>(`/api/v1/inspector/reports/${id}`, {
      method: "GET",
    });
  },

  async markAsCleaned(id: number): Promise<InspectorReportDetail> {
    return apiFetch<InspectorReportDetail>(
      `/api/v1/inspector/reports/${id}/status`,
      {
        method: "PATCH",
        body: JSON.stringify({ status: "CLEANED" }),
      }
    );
  },

  async fetchReportImageBlobUrl(imagemUrl: string): Promise<string> {
    const fullUrl = imagemUrl.startsWith("http")
      ? imagemUrl
      : `${API_URL}${imagemUrl}`;
    const response = await fetch(fullUrl, {
      method: "GET",
      credentials: "include",
    });
    if (!response.ok) {
      throw new Error(`Falha ao carregar imagem (${response.status})`);
    }
    const blob = await response.blob();
    return URL.createObjectURL(blob);
  },
};
