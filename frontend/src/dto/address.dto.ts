export interface AddressDto {
  id: number;
  street: string;
  postalCode: string;
  city: string;
  country: string;
  userId?: number;
  establishmentId?: number;
  creationDate: string;
  updatedDate?: string;
}

export interface CreateAddressRequest {
  street: string;
  postalCode: string;
  city: string;
  country: string;
}

export interface UpdateAddressRequest {
  street?: string;
  postalCode?: string;
  city?: string;
  country?: string;
}
