package com.quest.etna.service;

import com.quest.etna.dto.AddressDto;
import com.quest.etna.exception.ForbiddenException;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.interfaces.IAddressService;
import com.quest.etna.model.Address;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.repositories.AddressRepository;
import com.quest.etna.repositories.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

@Service
public class AddressService implements IAddressService {

  @Autowired
  private AddressRepository addressRepository;

  @Autowired
  private UserRepository userRepository;

  @Override
  public List<AddressDto> getAll(User currentUser) {
    List<Address> addresses = currentUser.getRole() == UserRole.ROLE_ADMIN
        ? StreamSupport.stream(addressRepository.findAll().spliterator(), false).toList()
        : addressRepository.findByUser(currentUser);

    return addresses.stream().map(AddressDto::new).toList();
  }

  @Override
  public AddressDto getById(Long id, User currentUser) {
    Address address = addressRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

    if (address.getUser().getId() != currentUser.getId() &&
        currentUser.getRole() != UserRole.ROLE_ADMIN) {
      throw new ForbiddenException("Access denied");
    }

    return new AddressDto(address);
  }

  @Override
  public AddressDto create(AddressDto address, User currentUser) {
    Address newAddress = new Address();
    newAddress.setStreet(address.getStreet());
    newAddress.setPostalCode(address.getPostalCode());
    newAddress.setCity(address.getCity());
    newAddress.setCountry(address.getCountry());
    User user = userRepository.findById(address.getUserId())
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    newAddress.setUser(user);
    return new AddressDto(addressRepository.save(newAddress));
  }

  @Override
  public AddressDto update(Long id, Map<String, Object> updates, User currentUser) {
    Address address = addressRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

    if (address.getUser().getId() != currentUser.getId() &&
        currentUser.getRole() != UserRole.ROLE_ADMIN) {
      throw new ForbiddenException("Access denied");
    }

    if (updates.containsKey("street"))
      address.setStreet((String) updates.get("street"));
    if (updates.containsKey("postalCode"))
      address.setPostalCode((String) updates.get("postalCode"));
    if (updates.containsKey("city"))
      address.setCity((String) updates.get("city"));
    if (updates.containsKey("country"))
      address.setCountry((String) updates.get("country"));

    return new AddressDto(addressRepository.save(address));
  }

  @Override
  public Map<String, Boolean> delete(Long id, User currentUser) {
    Address address = addressRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

    if (address.getUser().getId() != currentUser.getId() &&
        currentUser.getRole() != UserRole.ROLE_ADMIN) {
      throw new ForbiddenException("Access denied");
    }

    addressRepository.delete(address);
    return Map.of("success", true);
  }
}
