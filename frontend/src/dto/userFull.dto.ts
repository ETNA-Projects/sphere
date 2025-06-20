import { AddressDto } from "./address.dto";
import { UserRole } from "./user.dto";
import { EstablishmentDto } from "./establishment.dto";

export interface UserFullDto {
  id: number;
  username: string;
  role: UserRole;
  addresses: AddressDto[];
  establishment?: EstablishmentDto;
}

export interface UpdateUserFullRequest {
  username?: string;
  role?: UserRole;
  addresses?: AddressDto[];
}
