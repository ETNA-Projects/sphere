package com.quest.etna.service;

import com.quest.etna.dto.EstablishmentRequestDto;
import com.quest.etna.dto.EstablishmentResponseDto;
import com.quest.etna.model.Establishment;
import com.quest.etna.model.EstablishmentUser;
import com.quest.etna.model.User;
import com.quest.etna.interfaces.IEstablishmentService;
import com.quest.etna.repositories.EstablishmentRepository;
import com.quest.etna.mapper.EstablishmentMapper;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.repositories.UserRepository;
import com.quest.etna.model.Address;
import com.quest.etna.model.EstablishmentType;
import com.quest.etna.repositories.AddressRepository;

import jakarta.transaction.Transactional;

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

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private AddressRepository addressRepository;

  @Override
  public List<EstablishmentResponseDto> getAll(User user) {
    return establishmentRepository.findAll().stream()
        .map(establishmentMapper::toEstablishmentResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public EstablishmentResponseDto getById(int id, User user) {
    Establishment establishment = establishmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Establishment not found with id: " + id));
    return establishmentMapper.toEstablishmentResponseDto(establishment);
  }

  @Override
  public EstablishmentResponseDto create(EstablishmentRequestDto establishmentDto, User user) {
    Establishment establishment = establishmentMapper.toEstablishment(establishmentDto);

    if (establishmentDto.getManagerIds() != null && !establishmentDto.getManagerIds().isEmpty()) {
      List<EstablishmentUser> managers = ((List<User>) userRepository.findAllById(establishmentDto.getManagerIds()))
          .stream()
          .filter(u -> u instanceof EstablishmentUser)
          .map(u -> (EstablishmentUser) u)
          .collect(Collectors.toList());
      establishment.setManagers(managers);

      managers.forEach(m -> m.setEstablishment(establishment));
    }

    Establishment saved = establishmentRepository.save(establishment);

    return establishmentMapper.toEstablishmentResponseDto(saved);
  }

  @Override
  @Transactional
  public EstablishmentResponseDto update(int id, EstablishmentRequestDto establishmentDto, User user) {
    Establishment existing = establishmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Establishment not found"));

    existing.setName(establishmentDto.getName());
    existing.setType(EstablishmentType.valueOf(establishmentDto.getType()));

    if (establishmentDto.getAddressId() != null) {
      Address address = addressRepository.findById(Long.valueOf(establishmentDto.getAddressId()))
          .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
      existing.setAddress(address); // ou merge address fields
    }

    if (establishmentDto.getManagerIds() != null) {
      if (existing.getManagers() != null) {
        existing.getManagers().forEach(m -> m.setEstablishment(null));
      }

      List<EstablishmentUser> managers = ((List<User>) userRepository.findAllById(establishmentDto.getManagerIds()))
          .stream()
          .filter(u -> u instanceof EstablishmentUser)
          .map(u -> (EstablishmentUser) u)
          .peek(m -> m.setEstablishment(existing))
          .toList();

      existing.setManagers(managers);
    }

    return establishmentMapper.toEstablishmentResponseDto(existing);
  }

  @Override
  public void delete(int id, User user) {
    Establishment establishment = establishmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Establishment not found with id: " + id));
    establishmentRepository.delete(establishment);
  }

  @Override
  public List<EstablishmentResponseDto> searchByName(String name, User user) {
    return establishmentRepository.findByNameContainingIgnoreCase(name).stream()
        .map(establishmentMapper::toEstablishmentResponseDto)
        .collect(Collectors.toList());
  }
}