// src/lib/auth-api.ts
import axios, { type AxiosInstance } from "axios";

const BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8090";

/**
 * Instance “authApi” :
 * – AUCUN intercepteur (pas d’injection du JWT)
 * – Sert uniquement aux routes publiques : /authenticate, /register, /auth/refresh
 */
export const authApi: AxiosInstance = axios.create({
  baseURL: BASE_URL,
  timeout: 10_000, // 10 s de timeout (optionnel)
  headers: {
    "Content-Type": "application/json",
  },
});
