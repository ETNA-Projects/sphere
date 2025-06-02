package com.quest.etna.mapper;

import com.quest.etna.dto.AddressDto;
import com.quest.etna.model.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AddressMapper {

  AddressMapper INSTANCE = Mappers.getMapper(AddressMapper.class);

  // Address -> AddressDto
  @Mapping(target = "userId", source = "user.id")
  AddressDto toAddressDto(Address address);

  // AddressDto -> Address
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  Address toAddress(AddressDto addressDto);
}