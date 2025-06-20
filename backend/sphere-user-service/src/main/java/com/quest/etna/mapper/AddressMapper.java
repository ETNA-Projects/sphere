package com.quest.etna.mapper;

import com.quest.etna.dto.AddressDto;
import com.quest.etna.model.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AddressMapper {

  @Mapping(target = "userId", source = "user.id")
  AddressDto toAddressDto(Address address);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  Address toAddress(AddressDto addressDto);
}