import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { ExerciseDto } from "@/dto/exercise.dto";
import type {
  CreateExerciseRequest,
  UpdateExerciseRequest,
} from "@/dto/exercise.dto";

export const exerciseService = {
  async getAll(): Promise<ExerciseDto[]> {
    const response = await api.get<ExerciseDto[]>(API_ROUTES.EXERCISE.BASE);
    return response.data;
  },

  async getById(id: number): Promise<ExerciseDto> {
    const response = await api.get<ExerciseDto>(API_ROUTES.EXERCISE.DETAIL(id));
    return response.data;
  },

  async create(data: CreateExerciseRequest): Promise<ExerciseDto> {
    const response = await api.post<ExerciseDto>(
      API_ROUTES.EXERCISE.BASE,
      data
    );
    return response.data;
  },

  async update(id: number, data: UpdateExerciseRequest): Promise<ExerciseDto> {
    const response = await api.put<ExerciseDto>(
      API_ROUTES.EXERCISE.DETAIL(id),
      data
    );
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.EXERCISE.DETAIL(id));
  },
};
