package com.quest.etna.interfaces;

import com.quest.etna.dto.EstablishmentDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IEstablishmentService {

  List<EstablishmentDto> getAll(User user);

  EstablishmentDto getById(int id, User user);

  EstablishmentDto create(EstablishmentDto establishmentDto, User user);

  EstablishmentDto update(int id, EstablishmentDto establishmentDto, User user);

  void delete(int id, User user);

  List<EstablishmentDto> searchByName(String name, User user);
}