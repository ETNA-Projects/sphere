import { UserRole } from "./user.dto";

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  role: UserRole;
}

export interface RegisterResponse {
  id: number;
  username: string;
  role: string;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface UserMeResponse {
  username: string;
  roles: string[];
}
