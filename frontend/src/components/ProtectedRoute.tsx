import type { ReactNode } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

interface ProtectedRouteProps{
    children: ReactNode;
}

export function ProtectedRoute({children}: ProtectedRouteProps){
    const {isAuthenticated, isLoading} = useAuth();
    const location = useLocation();
    if(isLoading){
        return(    
            <div className="flex justify-center items-center min-h-[50vh]">
                <div className="rounded-full border border-[#c5cec7] bg-white p-4 shadow-md">
                    <span className="loading loading-spinner loading-lg text-primary" />
                </div>
            </div>
        );
    }
    if(!isAuthenticated){
        return <Navigate to="/login" state={{ from: location }} replace />;
    }
    return <>{children}</>;
}