import type { ReactNode } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import NotFoundPage from "../pages/NotFoundPage";

interface ProtectedRouteProps {
  children: ReactNode;
  allowedRoles?: string[];
  notFoundOnUnauthorized?: boolean;
}

export function ProtectedRoute({
  children,
  allowedRoles,
  notFoundOnUnauthorized = false,
}: ProtectedRouteProps) {
  const { isAuthenticated, isLoading, user } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <div className="flex justify-center items-center min-h-[50vh]">
        <div className="rounded-full border border-[#c5cec7] bg-white p-4 shadow-md">
          <span className="loading loading-spinner loading-lg text-primary" />
        </div>
      </div>
    );
  }

  if (!isAuthenticated) {
    if (notFoundOnUnauthorized) {
      return <NotFoundPage />;
    }
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (allowedRoles && allowedRoles.length > 0) {
    const userRoles = user?.papel ?? [];
    const hasAccess = allowedRoles.some((role) => userRoles.includes(role));
    if (!hasAccess) {
      if (notFoundOnUnauthorized) {
        return <NotFoundPage />;
      }
      return <Navigate to="/" replace />;
    }
  }

  return <>{children}</>;
}
