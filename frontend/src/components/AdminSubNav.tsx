import { NavLink } from "react-router-dom";

export default function AdminSubNav() {
  return (
    <nav
      aria-label="Navegação administrativa"
      className="flex flex-wrap items-center gap-2 rounded-2xl border border-[#d6d0c4] bg-[#faf8f3] p-1.5"
    >
      <NavLink
        to="/admin"
        end
        className={({ isActive }) =>
          `inline-flex items-center gap-2 rounded-xl px-4 py-2 text-sm font-semibold transition-colors ${
            isActive
              ? "bg-[#5e642c] text-white shadow-xs"
              : "text-[#4a423a] hover:bg-[#ece6d9]"
          }`
        }
      >
        <i className="fa-solid fa-chart-pie" aria-hidden="true" />
        <span>Visão Geral</span>
      </NavLink>

      <NavLink
        to="/admin/usuarios"
        className={({ isActive }) =>
          `inline-flex items-center gap-2 rounded-xl px-4 py-2 text-sm font-semibold transition-colors ${
            isActive
              ? "bg-[#5e642c] text-white shadow-xs"
              : "text-[#4a423a] hover:bg-[#ece6d9]"
          }`
        }
      >
        <i className="fa-solid fa-users-gear" aria-hidden="true" />
        <span>Usuários &amp; Inspetores</span>
      </NavLink>
    </nav>
  );
}
