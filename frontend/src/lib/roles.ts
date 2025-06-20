// src/utils/role.ts
import type { UserDto } from "@/dto/user.dto";

export function isAdmin(user: UserDto | null): boolean {
  return user?.role === "ROLE_ADMIN";
}

export function isTeacher(user: UserDto | null): boolean {
  return user?.role === "ROLE_TEACHER";
}

export function isStudent(user: UserDto | null): boolean {
  return user?.role === "ROLE_STUDENT";
}

export function isEstablishment(user: UserDto | null): boolean {
  return user?.role === "ROLE_ESTABLISHMENT";
}
