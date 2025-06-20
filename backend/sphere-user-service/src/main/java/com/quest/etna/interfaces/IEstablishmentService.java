package com.quest.etna.interfaces;

import com.quest.etna.dto.EstablishmentRequestDto;
import com.quest.etna.dto.EstablishmentResponseDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IEstablishmentService {

  List<EstablishmentResponseDto> getAll(User user);

  EstablishmentResponseDto getById(int id, User user);

  EstablishmentResponseDto create(EstablishmentRequestDto establishmentDto, User user);

  EstablishmentResponseDto update(int id, EstablishmentRequestDto establishmentDto, User user);

  void delete(int id, User user);

  List<EstablishmentResponseDto> searchByName(String name, User user);
}