import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from "react";
import { ApiError } from "../services/api";
import { authService } from "../services/auhtService";
import type { LoginRequest, RegisterRequest, User } from "../types/auth";
import {
  cleanupLegacyStorage,
  readPersistedValue,
  removePersistedValue,
  writePersistedValue,
} from "../utils/persistedStorage";

const SESSION_HINT_KEY = "has-session";
const SESSION_HINT_VERSION = 1;
const LEGACY_KEYS = [
  "access_token",
  "acess_token",
  "trashbusters_demo",
  "demo_mode",
  "demoState",
] as const;

function hasSessionHint(): boolean {
  return readPersistedValue<boolean>(SESSION_HINT_KEY, {
    version: SESSION_HINT_VERSION,
    defaultValue: false,
    validate: (value): value is boolean => typeof value === "boolean",
  });
}

interface AuthContextValue {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(() => hasSessionHint());

  const clearSession = useCallback(() => {
    removePersistedValue(SESSION_HINT_KEY);
    setUser(null);
  }, []);

  const refreshUser = useCallback(async () => {
    try {
      const currentUser = await authService.getCurrentUser();
      writePersistedValue(SESSION_HINT_KEY, SESSION_HINT_VERSION, true);
      setUser(currentUser);
    } catch (error) {
      if (
        error instanceof ApiError &&
        (error.status === 401 || error.status === 403)
      ) {
        clearSession();
      }
      throw error;
    }
  }, [clearSession]);

  useEffect(() => {
    let active = true;

    cleanupLegacyStorage(LEGACY_KEYS);

    if (!hasSessionHint()) {
      return;
    }

    authService
      .getCurrentUser()
      .then((currentUser) => {
        if (active) {
          setUser(currentUser);
        }
      })
      .catch(() => {
        if (active) {
          clearSession();
        }
      })
      .finally(() => {
        if (active) {
          setIsLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, [clearSession]);

  const login = useCallback(
    async (data: LoginRequest) => {
      await authService.login(data);
      await refreshUser();
    },
    [refreshUser]
  );

  const register = useCallback(async (data: RegisterRequest) => {
    await authService.register(data);
  }, []);

  const logout = useCallback(async () => {
    clearSession();
    try {
      await authService.logout();
    } catch {
      // Ignora erro de rede no logout pois o estado local já foi encerrado
    }
  }, [clearSession]);

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user),
        isLoading,
        login,
        register,
        logout,
        refreshUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth deve ser usado dentro de um AuthProvider");
  }
  return context;
}
