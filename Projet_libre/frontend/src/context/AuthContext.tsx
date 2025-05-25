"use client";

import { createContext, useState, useEffect, useRef } from "react";
import { authService } from "@/services/auth.service";
import { useRouter } from "next/navigation";
import type { UserDto } from "@/dto/user.dto";
import { storageService } from "@/services/storage.service";
import { AxiosError } from "axios";

interface AuthContextProps {
  user: UserDto | null;
  isLoading: boolean;
  setUser: (user: UserDto | null) => void;
  logout: () => void;
  refreshUser: () => Promise<void>;
}

export const AuthContext = createContext<AuthContextProps | undefined>(
  undefined
);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserDto | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const router = useRouter();
  const refreshIntervalRef = useRef<NodeJS.Timeout | null>(null);

  const refreshUser = async () => {
    try {
      const token = storageService.getAccessToken();
      if (!token) {
        setUser(null);
        setIsLoading(false);
        return;
      }

      try {
        const data = await authService.getCurrentUser();
        setUser(data);
      } catch (error: unknown) {
        // ✅ Gestion améliorée des erreurs
        if (error instanceof AxiosError) {
          // 401 = token expiré, essayer de rafraîchir
          if (error.response?.status === 401) {
            try {
              const newToken = await authService.refreshAccessToken();
              if (newToken) {
                const data = await authService.getCurrentUser();
                setUser(data);
                return;
              }
            } catch (refreshError) {
              console.error("Erreur lors du rafraîchissement:", refreshError);
            }
          }
          // ✅ 403 = accès refusé, mais ne pas déconnecter
          else if (error.response?.status === 403) {
            console.warn(
              "Accès refusé pour getCurrentUser, mais utilisateur toujours connecté"
            );
            // Ne pas déconnecter l'utilisateur, il pourrait juste ne pas avoir accès à certaines infos
            return;
          }
        }

        // Pour toutes les autres erreurs, déconnecter
        throw error;
      }
    } catch (error) {
      console.error("Erreur lors de la récupération de l'utilisateur:", error);
      setUser(null);
      storageService.clearTokens();
    } finally {
      setIsLoading(false);
    }
  };

  const logout = () => {
    if (refreshIntervalRef.current) {
      clearInterval(refreshIntervalRef.current);
      refreshIntervalRef.current = null;
    }
    storageService.clearTokens();
    setUser(null);
    router.push("/login");
  };

  useEffect(() => {
    const initializeAuth = async () => {
      const token = storageService.getAccessToken();
      if (!token) {
        setUser(null);
        setIsLoading(false);
        return;
      }

      await refreshUser();
    };

    initializeAuth();

    const setupRefreshInterval = () => {
      if (refreshIntervalRef.current) {
        clearInterval(refreshIntervalRef.current);
      }

      refreshIntervalRef.current = setInterval(async () => {
        const token = storageService.getAccessToken();
        if (token) {
          try {
            await authService.refreshAccessToken();
          } catch (error) {
            console.error("Erreur lors du rafraîchissement du token:", error);
            logout();
          }
        }
      }, 23 * 60 * 60 * 1000);
    };

    setupRefreshInterval();

    return () => {
      if (refreshIntervalRef.current) {
        clearInterval(refreshIntervalRef.current);
      }
    };
  }, []);

  return (
    <AuthContext.Provider
      value={{ user, isLoading, setUser, logout, refreshUser }}
    >
      {children}
    </AuthContext.Provider>
  );
}
