import { API_ROUTES } from "@/constants/routes";
import api from "./api";
import type { AddressDto } from "@/dto/address.dto";

export const addressService = {
  async getByUserId(userId: number): Promise<AddressDto[]> {
    const response = await api.get<AddressDto[]>(
      API_ROUTES.ADDRESS.BY_USER(userId)
    );
    return response.data;
  },

  async create(address: Partial<AddressDto>): Promise<AddressDto> {
    const response = await api.post<AddressDto>(
      API_ROUTES.ADDRESS.BASE,
      address
    );
    return response.data;
  },

  async update(id: number, address: Partial<AddressDto>): Promise<AddressDto> {
    const response = await api.put<AddressDto>(
      API_ROUTES.ADDRESS.DETAIL(id),
      address
    );
    return response.data;
  },

  async delete(id: number): Promise<void> {
    await api.delete(API_ROUTES.ADDRESS.DETAIL(id));
  },
};
