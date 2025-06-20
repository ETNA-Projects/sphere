import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { ChapterDto } from "@/dto/chapter.dto";
import type {
  CreateChapterRequest,
  UpdateChapterRequest,
} from "@/dto/chapter.dto";

export const chapterService = {
  async getAll(): Promise<ChapterDto[]> {
    const response = await api.get<ChapterDto[]>(API_ROUTES.CHAPTER.BASE);
    return response.data;
  },

  async getById(id: number): Promise<ChapterDto> {
    const response = await api.get<ChapterDto>(API_ROUTES.CHAPTER.DETAIL(id));
    return response.data;
  },

  async create(data: CreateChapterRequest): Promise<ChapterDto> {
    const response = await api.post<ChapterDto>(API_ROUTES.CHAPTER.BASE, data);
    return response.data;
  },

  async update(id: number, data: UpdateChapterRequest): Promise<ChapterDto> {
    const response = await api.put<ChapterDto>(
      API_ROUTES.CHAPTER.DETAIL(id),
      data
    );
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.CHAPTER.DETAIL(id));
  },
};
