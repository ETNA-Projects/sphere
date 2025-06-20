package com.quest.etna.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.quest.etna.dto.EstablishmentRequestDto;
import com.quest.etna.dto.EstablishmentResponseDto;
import com.quest.etna.model.Establishment;

@Mapper(componentModel = "spring")
public interface EstablishmentMapper {

  // Establishment -> EstablishmentResponseDto
  @Mapping(target = "managerUsernames", expression = "java(mapManagerUsernames(establishment))")
  EstablishmentResponseDto toEstablishmentResponseDto(Establishment establishment);

  // EstablishmentRequestDto -> Establishment
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "address", ignore = true)
  @Mapping(target = "managers", ignore = true)
  @Mapping(target = "classes", ignore = true)
  @Mapping(target = "users", ignore = true)
  Establishment toEstablishment(EstablishmentRequestDto establishmentRequestDto);

  default List<String> mapManagerUsernames(Establishment establishment) {
    if (establishment.getManagers() == null)
      return null;
    return establishment.getManagers().stream().map(m -> m.getUsername()).collect(Collectors.toList());
  }
}
