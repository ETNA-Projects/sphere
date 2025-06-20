import { AddressDto } from "./address.dto";

export interface EstablishmentDto {
  id: number;
  name: string;
  type: string;
  address?: AddressDto;
  managerUsernames?: string[];
}

export interface CreateEstablishmentRequest {
  name: string;
  type: string;
  addressId?: number;
  managerIds?: number[];
}

export interface UpdateEstablishmentRequest {
  name?: string;
  type?: string;
  addressId?: number;
  managerIds?: number[];
}
