package com.quest.etna.service;

import com.quest.etna.dto.EstablishmentDto;
import com.quest.etna.model.Establishment;
import com.quest.etna.model.User;
import com.quest.etna.interfaces.IEstablishmentService;
import com.quest.etna.repositories.EstablishmentRepository;
import com.quest.etna.mapper.EstablishmentMapper;
import com.quest.etna.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EstablishmentService implements IEstablishmentService {

  @Autowired
  private EstablishmentRepository establishmentRepository;

  @Autowired
  private EstablishmentMapper establishmentMapper;

  @Override
  public List<EstablishmentDto> getAll(User user) {
    return establishmentRepository.findAll().stream()
        .map(establishmentMapper::toEstablishmentDto)
        .collect(Collectors.toList());
  }

  @Override
  public EstablishmentDto getById(int id, User user) {
    Establishment establishment = establishmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Establishment not found with id: " + id));
    return establishmentMapper.toEstablishmentDto(establishment);
  }

  @Override
  public EstablishmentDto create(EstablishmentDto establishmentDto, User user) {
    Establishment savedEstablishment = establishmentRepository
        .save(establishmentMapper.toEstablishment(establishmentDto));
    return establishmentMapper.toEstablishmentDto(savedEstablishment);
  }

  @Override
  public EstablishmentDto update(int id, EstablishmentDto establishmentDto, User user) {
    Establishment existingEstablishment = establishmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Establishment not found with id: " + id));

    Establishment establishment = establishmentMapper.toEstablishment(establishmentDto);
    establishment.setId(id);
    Establishment updatedEstablishment = establishmentRepository.save(establishment);
    return establishmentMapper.toEstablishmentDto(updatedEstablishment);
  }

  @Override
  public void delete(int id, User user) {
    Establishment establishment = establishmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Establishment not found with id: " + id));

    establishmentRepository.deleteById(id);
  }

  @Override
  public List<EstablishmentDto> searchByName(String name, User user) {
    return establishmentRepository.findByNameContainingIgnoreCase(name).stream()
        .map(establishmentMapper::toEstablishmentDto)
        .collect(Collectors.toList());
  }
}