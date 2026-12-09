import { apiFetch } from "./api";
import type {
  AdminOverview,
  AdminUser,
  AssignableUserRole,
  UserRoleFilter,
} from "../types/admin";
import type { PageResponse } from "../types/inspector";

export interface AdminUsersQuery {
  search?: string;
  role?: UserRoleFilter;
  page?: number;
  size?: number;
}

export const adminService = {
  async getOverview(): Promise<AdminOverview> {
    return apiFetch<AdminOverview>("/api/v1/admin/overview", {
      method: "GET",
    });
  },

  async getUsers(query: AdminUsersQuery = {}): Promise<PageResponse<AdminUser>> {
    const params = new URLSearchParams();
    if (query.search?.trim()) params.set("search", query.search.trim());
    if (query.role) params.set("role", query.role);
    params.set("page", String(query.page ?? 0));
    params.set("size", String(query.size ?? 15));

    return apiFetch<PageResponse<AdminUser>>(
      `/api/v1/admin/users?${params.toString()}`,
      { method: "GET" }
    );
  },

  async updateUserRole(
    id: number,
    papel: AssignableUserRole
  ): Promise<AdminUser> {
    return apiFetch<AdminUser>(`/api/v1/admin/users/${id}/role`, {
      method: "PATCH",
      body: JSON.stringify({ papel }),
    });
  },
};
