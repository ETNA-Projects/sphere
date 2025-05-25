package com.quest.etna.interfaces;

import com.quest.etna.dto.AddressDto;
import com.quest.etna.model.User;

import java.util.List;
import java.util.Map;

public interface IAddressService {
  /**
   * Get all addresses
   * 
   * @param currentUser
   * @return List<AddressDto>
   */
  List<AddressDto> getAll(User currentUser);

  /**
   * Get an address by id
   * 
   * @param id
   * @param currentUser
   * @return AddressDto
   */
  AddressDto getById(Long id, User currentUser);

  /**
   * Create an address
   * 
   * @param dto
   * @param currentUser
   * @return AddressDto
   */
  AddressDto create(AddressDto dto, User currentUser);

  /**
   * Update an address
   * 
   * @param id
   * @param updates
   * @param currentUser
   * @return AddressDto
   */
  AddressDto update(Long id, Map<String, Object> updates, User currentUser);

  /**
   * Delete an address
   * 
   * @param id
   * @param currentUser
   * @return Map<String, Boolean>
   */
  Map<String, Boolean> delete(Long id, User currentUser);
}
