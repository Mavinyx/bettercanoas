import type { CategoriaLixo } from "./denuncia";

export interface AdminCategoriaCount {
  categoria: CategoriaLixo;
  total: number;
}

export interface AdminBairroDenuncias {
  bairroId: number;
  bairroNome: string;
  pendentes: number;
}

export interface AdminDenunciasOverview {
  total: number;
  validadas: number;
  limpas: number;
  rejeitadasIa: number;
  taxaLimpeza: number;
  porCategoria: AdminCategoriaCount[];
  topBairrosPendentes: AdminBairroDenuncias[];
}

export interface AdminBairroCritico {
  bairroId: number | null;
  bairroNome: string;
  inimigoNome: string;
  hpAtual: number;
  hpMax: number;
  status: "ATIVO" | "DERROTADO";
}

export interface AdminInimigosOverview {
  total: number;
  ativos: number;
  derrotados: number;
  hpAtualTotal: number;
  hpMaxTotal: number;
  bairrosCriticos: AdminBairroCritico[];
}

export interface AdminTopUser {
  id: number;
  nome: string | null;
  login: string;
  xp: number;
}

export interface AdminUsuariosOverview {
  total: number;
  jogadores: number;
  inspetores: number;
  administradores: number;
  topPorXp: AdminTopUser[];
}

export interface AdminOverview {
  denuncias: AdminDenunciasOverview;
  inimigos: AdminInimigosOverview;
  usuarios: AdminUsuariosOverview;
}

export interface AdminUser {
  id: number;
  nome: string | null;
  login: string;
  xp: number;
  papeis: string[];
  admin: boolean;
  inspetor: boolean;
}

export type UserRoleFilter = "" | "PLAYER" | "INSPECTOR" | "ADMIN";
export type AssignableUserRole = "PLAYER" | "INSPECTOR";
