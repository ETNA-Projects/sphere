import axios, { type AxiosRequestConfig } from "axios";
import { storageService } from "./storage.service";
import { authService } from "./auth.service";

const BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8090";

const api = axios.create({
  baseURL: BASE_URL,
});

// 🔐 Intercepteur des requêtes pour ajouter le token
api.interceptors.request.use((config) => {
  config.headers = config.headers ?? {};

  const accessToken = storageService.getAccessToken();

  if (accessToken) {
    config.headers["Authorization"] = `Bearer ${accessToken}`;
  }

  // 🔧 Gestion automatique du Content-Type
  if (config.data instanceof FormData) {
    delete config.headers["Content-Type"]; // Laisse Axios gérer
  } else {
    config.headers["Content-Type"] = "application/json";
  }

  return config;
});

// ⚠️ Intercepteur des réponses pour gérer les erreurs d'authentification
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config as AxiosRequestConfig & {
      _retry?: boolean;
    };

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        const newAccessToken = await authService.refreshAccessToken();

        if (newAccessToken) {
          originalRequest.headers = {
            ...originalRequest.headers,
            Authorization: `Bearer ${newAccessToken}`,
          };
          return api(originalRequest); // ✅ Rejoue la requête échouée
        }
      } catch {
        // Si le rafraîchissement échoue, on déconnecte
        authService.logout();
      }
    }

    // Token non valide ou expiré
    if (error.response?.status === 403) {
      error.isAccessDenied = true;
    }

    return Promise.reject(error);
  }
);

// 🪵 Logs pour le mode développement
if (process.env.NODE_ENV === "development") {
  api.interceptors.request.use((config) => {
    return config;
  });

  api.interceptors.response.use((response) => {
    return response;
  });
}

export default api;
