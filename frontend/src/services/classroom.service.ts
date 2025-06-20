import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { ClassroomDto } from "@/dto/classroom.dto";
import type {
  CreateClassroomRequest,
  UpdateClassroomRequest,
} from "@/dto/classroom.dto";

export const classroomService = {
  async getAll(): Promise<ClassroomDto[]> {
    const response = await api.get<ClassroomDto[]>(API_ROUTES.CLASSROOM.BASE);
    return response.data;
  },

  async getById(id: number): Promise<ClassroomDto> {
    const response = await api.get<ClassroomDto>(
      API_ROUTES.CLASSROOM.DETAIL(id)
    );
    return response.data;
  },

  async getMyClassrooms(): Promise<ClassroomDto[]> {
    const response = await api.get<ClassroomDto[]>(
      API_ROUTES.CLASSROOM.MY_CLASSROOMS
    );
    return response.data;
  },

  async create(data: CreateClassroomRequest): Promise<ClassroomDto> {
    const response = await api.post<ClassroomDto>(
      API_ROUTES.CLASSROOM.BASE,
      data
    );
    return response.data;
  },

  async update(
    id: number,
    data: UpdateClassroomRequest
  ): Promise<ClassroomDto> {
    const response = await api.put<ClassroomDto>(
      API_ROUTES.CLASSROOM.DETAIL(id),
      data
    );
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.CLASSROOM.DETAIL(id));
  },

  async getByEstablishment(establishmentId: number): Promise<ClassroomDto[]> {
    const response = await api.get<ClassroomDto[]>(
      API_ROUTES.CLASSROOM.BY_ESTABLISHMENT(establishmentId)
    );
    return response.data;
  },

  async getByMainTeacher(teacherId: number): Promise<ClassroomDto[]> {
    const response = await api.get<ClassroomDto[]>(
      API_ROUTES.CLASSROOM.BY_TEACHER(teacherId)
    );
    return response.data;
  },

  async searchByName(name: string): Promise<ClassroomDto[]> {
    const response = await api.get<ClassroomDto[]>(
      API_ROUTES.CLASSROOM.SEARCH,
      {
        params: { name },
      }
    );
    return response.data;
  },
};
