export type UserRole =
  | "ROLE_TEACHER"
  | "ROLE_STUDENT"
  | "ROLE_ADMIN"
  | "ROLE_ESTABLISHMENT";

export interface UserDto {
  id: number;
  username: string;
  role: UserRole;
}

export interface UserRegisterDto {
  id: number;
  username: string;
  role: UserRole;
}

export interface CreateUserRequest {
  username: string;
  password: string;
  role: UserRole;
  establishmentId: number;
}

export interface UpdateUserRequest {
  username?: string;
  role?: UserRole;
}
