// src/utils/role.ts
import type { UserDto } from "@/dto/user.dto";

export function isAdmin(user: UserDto | null): boolean {
  return user?.role === "ROLE_ADMIN";
}

export function isUser(user: UserDto | null): boolean {
  return user?.role === "ROLE_USER";
}
