import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { DocumentDto } from "@/dto/document.dto";
import type {
  CreateDocumentRequest,
  UpdateDocumentRequest,
} from "@/dto/document.dto";

export const documentService = {
  async getAll(): Promise<DocumentDto[]> {
    const response = await api.get<DocumentDto[]>(API_ROUTES.DOCUMENT.BASE);
    return response.data;
  },

  async getById(id: number): Promise<DocumentDto> {
    const response = await api.get<DocumentDto>(API_ROUTES.DOCUMENT.DETAIL(id));
    return response.data;
  },

  async create(data: CreateDocumentRequest): Promise<DocumentDto> {
    const response = await api.post<DocumentDto>(
      API_ROUTES.DOCUMENT.BASE,
      data
    );
    return response.data;
  },

  async update(id: number, data: UpdateDocumentRequest): Promise<DocumentDto> {
    const response = await api.put<DocumentDto>(
      API_ROUTES.DOCUMENT.DETAIL(id),
      data
    );
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.DOCUMENT.DETAIL(id));
  },
};
