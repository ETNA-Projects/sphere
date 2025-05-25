import router from "next/router";
import api from "./api";
import { authApi } from "./auth-api";
import { storageService } from "./storage.service";
import { API_ROUTES } from "@/constants/routes";
import type {
  RegisterRequest,
  LoginRequest,
  LoginResponse,
  RefreshTokenRequest,
  RegisterResponse,
} from "@/dto/auth.dto";
import type { UserDto } from "@/dto/user.dto";

export const authService = {
  async refreshAccessToken(): Promise<string | null> {
    try {
      const refreshToken = storageService.getRefreshToken();
      if (!refreshToken) return null;

      const res = await authApi.post<LoginResponse>(API_ROUTES.AUTH.REFRESH, {
        refreshToken,
      } as RefreshTokenRequest);

      storageService.setAccessToken(res.data.accessToken);
      // On garde le même refresh token car il est toujours valide
      return res.data.accessToken;
    } catch {
      storageService.clearTokens();
      return null;
    }
  },

  async login(data: LoginRequest): Promise<LoginResponse> {
    const res = await authApi.post<LoginResponse>(API_ROUTES.AUTH.LOGIN, data);
    storageService.setAccessToken(res.data.accessToken);
    storageService.setRefreshToken(res.data.refreshToken);
    return res.data;
  },

  async register(data: RegisterRequest): Promise<RegisterResponse> {
    console.log(data);
    const res = await authApi.post<RegisterResponse>(
      API_ROUTES.AUTH.REGISTER,
      data
    );
    return res.data;
  },

  async getCurrentUser(): Promise<UserDto> {
    const token = storageService.getAccessToken();
    if (!token) throw new Error("Aucun token disponible");
    const res = await api.get<UserDto>(API_ROUTES.AUTH.ME);
    return res.data;
  },

  logout(): void {
    storageService.clearTokens();
    router.push("/login");
  },
};
