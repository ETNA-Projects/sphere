import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { QuizDto } from "@/dto/quiz.dto";
import type { CreateQuizRequest, UpdateQuizRequest } from "@/dto/quiz.dto";

export const quizService = {
  async getAll(): Promise<QuizDto[]> {
    const response = await api.get<QuizDto[]>(API_ROUTES.QUIZ.BASE);
    return response.data;
  },

  async getById(id: number): Promise<QuizDto> {
    const response = await api.get<QuizDto>(API_ROUTES.QUIZ.DETAIL(id));
    return response.data;
  },

  async create(data: CreateQuizRequest): Promise<QuizDto> {
    const response = await api.post<QuizDto>(API_ROUTES.QUIZ.BASE, data);
    return response.data;
  },

  async update(id: number, data: UpdateQuizRequest): Promise<QuizDto> {
    const response = await api.put<QuizDto>(API_ROUTES.QUIZ.DETAIL(id), data);
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.QUIZ.DETAIL(id));
  },
};
