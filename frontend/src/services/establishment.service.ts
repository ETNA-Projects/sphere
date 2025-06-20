import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { EstablishmentDto } from "@/dto/establishment.dto";
import type {
  CreateEstablishmentRequest,
  UpdateEstablishmentRequest,
} from "@/dto/establishment.dto";

export const establishmentService = {
  async getAll(): Promise<EstablishmentDto[]> {
    const response = await api.get<EstablishmentDto[]>(
      API_ROUTES.ESTABLISHMENT.BASE
    );
    return response.data;
  },

  async getById(id: number): Promise<EstablishmentDto> {
    const response = await api.get<EstablishmentDto>(
      API_ROUTES.ESTABLISHMENT.DETAIL(id)
    );
    return response.data;
  },

  async create(data: CreateEstablishmentRequest): Promise<EstablishmentDto> {
    const response = await api.post<EstablishmentDto>(
      API_ROUTES.ESTABLISHMENT.BASE,
      data
    );
    return response.data;
  },

  async update(
    id: number,
    data: UpdateEstablishmentRequest
  ): Promise<EstablishmentDto> {
    const response = await api.put<EstablishmentDto>(
      API_ROUTES.ESTABLISHMENT.DETAIL(id),
      data
    );
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.ESTABLISHMENT.DETAIL(id));
  },
};
