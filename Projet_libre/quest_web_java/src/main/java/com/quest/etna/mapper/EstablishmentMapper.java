package com.quest.etna.mapper;

import com.quest.etna.dto.EstablishmentDto;
import com.quest.etna.model.Establishment;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface EstablishmentMapper {

  EstablishmentMapper INSTANCE = Mappers.getMapper(EstablishmentMapper.class);

  // Establishment -> EstablishmentDto
  EstablishmentDto toEstablishmentDto(Establishment establishment);

  // EstablishmentDto -> Establishment
  Establishment toEstablishment(EstablishmentDto establishmentDto);
}