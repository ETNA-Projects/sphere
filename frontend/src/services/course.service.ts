import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { CourseDto } from "@/dto/course.dto";
import type {
  CreateCourseRequest,
  UpdateCourseRequest,
} from "@/dto/course.dto";

export const courseService = {
  async getAll(): Promise<CourseDto[]> {
    const response = await api.get<CourseDto[]>(API_ROUTES.COURSE.BASE);
    return response.data;
  },

  async getById(id: number): Promise<CourseDto> {
    const response = await api.get<CourseDto>(API_ROUTES.COURSE.DETAIL(id));
    return response.data;
  },

  async create(data: CreateCourseRequest): Promise<CourseDto> {
    const response = await api.post<CourseDto>(API_ROUTES.COURSE.BASE, data);
    return response.data;
  },

  async update(id: number, data: UpdateCourseRequest): Promise<CourseDto> {
    const response = await api.put<CourseDto>(
      API_ROUTES.COURSE.DETAIL(id),
      data
    );
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.COURSE.DETAIL(id));
  },
};
