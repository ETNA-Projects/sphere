import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { UserDto, CreateUserRequest } from "@/dto/user.dto";
import { UserFullDto } from "@/dto/userFull.dto";

export const userService = {
  async getAll(): Promise<UserDto[]> {
    const response = await api.get<UserDto[]>(API_ROUTES.USER.BASE);
    return response.data;
  },

  async create(data: CreateUserRequest): Promise<UserDto> {
    const response = await api.post<UserDto>(API_ROUTES.USER.BASE, data);
    return response.data;
  },

  async getById(id: number): Promise<UserDto> {
    const response = await api.get<UserDto>(API_ROUTES.USER.DETAIL(id));
    return response.data;
  },

  async getFullById(id: number): Promise<UserFullDto> {
    const response = await api.get<UserFullDto>(
      API_ROUTES.USER.FULL_DETAIL(id)
    );
    return response.data;
  },

  async getStudentsByEstablishment(
    establishmentId: number
  ): Promise<UserFullDto[]> {
    const response = await api.get<UserFullDto[]>(
      API_ROUTES.USER.STUDENTS_BY_ESTABLISHMENT(establishmentId)
    );
    return response.data;
  },

  async getUsersByClassroom(classroomId: number): Promise<UserFullDto[]> {
    const response = await api.get<UserFullDto[]>(
      API_ROUTES.USER.USERS_BY_CLASSROOM(classroomId)
    );
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.USER.DETAIL(id));
  },

  async update(id: number, data: Partial<UserDto>): Promise<UserDto> {
    const response = await api.put<UserDto>(API_ROUTES.USER.DETAIL(id), data);
    return response.data;
  },

  async updateFull(
    id: number,
    data: Partial<UserFullDto>
  ): Promise<UserFullDto> {
    const response = await api.put<UserFullDto>(
      API_ROUTES.USER.FULL_DETAIL(id),
      data
    );
    return response.data;
  },
};
