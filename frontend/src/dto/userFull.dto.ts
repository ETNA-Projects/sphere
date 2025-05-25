import { AddressDto } from "./address.dto";

export interface UserFullDto {
  id: number;
  username: string;
  role: string;
  addresses: AddressDto[];
}
