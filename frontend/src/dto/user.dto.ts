export type UserRole = "ROLE_USER" | "ROLE_ADMIN";

export interface UserDto {
  id: number;
  role: UserRole;
  username: string;
}

export interface UserRegisterDto {
  username: string;
  password: string;
}
