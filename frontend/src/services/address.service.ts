import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { AddressDto } from "@/dto/address.dto";
import type {
  CreateAddressRequest,
  UpdateAddressRequest,
} from "@/dto/address.dto";

export const addressService = {
  async getAll(): Promise<AddressDto[]> {
    const response = await api.get<AddressDto[]>(API_ROUTES.ADDRESS.BASE);
    return response.data;
  },

  async getById(id: number): Promise<AddressDto> {
    const response = await api.get<AddressDto>(API_ROUTES.ADDRESS.DETAIL(id));
    return response.data;
  },

  async create(data: CreateAddressRequest): Promise<AddressDto> {
    const response = await api.post<AddressDto>(API_ROUTES.ADDRESS.BASE, data);
    return response.data;
  },

  async update(id: number, data: UpdateAddressRequest): Promise<AddressDto> {
    const response = await api.put<AddressDto>(
      API_ROUTES.ADDRESS.DETAIL(id),
      data
    );
    return response.data;
  },

  async delete(id: number): Promise<{ success: boolean }> {
    const response = await api.delete<{ success: boolean }>(
      API_ROUTES.ADDRESS.DETAIL(id)
    );
    return response.data;
  },
};
