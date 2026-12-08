import type { CategoriaLixo, InimigoDTO, StatusDenuncia } from "./denuncia";

export interface InspectorMapItem {
  id: number;
  latitude: number;
  longitude: number;
  status: StatusDenuncia;
  categoria: CategoriaLixo;
  severidade: number;
  bairro: string | null;
}

export interface InspectorReportSummary {
  id: number;
  status: StatusDenuncia;
  criadoEm: string;
  endereco: string | null;
  categoria: CategoriaLixo;
  severidade: number;
  dano: number;
  latitude: number;
  longitude: number;
}

export interface InspectorReportUser {
  id: number;
  login: string;
  nome: string;
}

export interface InspectorReportDetail {
  id: number;
  imagemUrl: string | null;
  endereco: string | null;
  latitude: number;
  longitude: number;
  categoria: CategoriaLixo;
  severidade: number;
  justificativaIa: string | null;
  status: StatusDenuncia;
  criadoEm: string;
  usuario: InspectorReportUser | null;
  dano: number;
  inimigo: InimigoDTO | null;
}

export interface InspectorReportFilters {
  status?: StatusDenuncia | "";
  bairroId?: string;
  categoria?: CategoriaLixo | "";
  severidade?: string;
  dataInicio?: string;
  dataFim?: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const STATUS_DENUNCIA_LABELS: Record<StatusDenuncia, string> = {
  VALIDATED: "Validada",
  CLEANED: "Limpo",
  REJECTED_AI: "Rejeitada pela IA",
};

export function getInspectorStatusBadgeClass(status: StatusDenuncia): string {
  if (status === "CLEANED") return "badge-success text-green-950";
  if (status === "VALIDATED") return "badge-warning text-amber-950";
  return "badge-error text-white";
}
