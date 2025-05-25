package com.quest.etna.service;

import com.quest.etna.dto.UserFullDto;
import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.interfaces.IUserService;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.model.Address;
import com.quest.etna.repositories.AddressRepository;
import com.quest.etna.repositories.UserRepository;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.exception.ForbiddenException;
import com.quest.etna.exception.ConflictException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Service
public class UserService implements IUserService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private AddressRepository addressRepository;

  @Override
  public List<UserRegisterDto> getAllUsers(User currentUser) {
    List<UserRegisterDto> users = new ArrayList<>();
    userRepository.findAll().forEach(user -> users.add(new UserRegisterDto(user)));
    return users;
  }

  @Override
  public UserRegisterDto getUserById(int id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    return new UserRegisterDto(user);
  }

  @Override
  public UserFullDto getUserFullById(int id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    return new UserFullDto(user);
  }

  @Override
  public UserRegisterDto updateUser(int id, Map<String, Object> updates, User currentUser) {
    User targetUser = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    if (!currentUser.getRole().equals(UserRole.ROLE_ADMIN) && currentUser.getId() != targetUser.getId()) {
      throw new ForbiddenException("Access denied");
    }

    if (updates.containsKey("username")) {
      String newUsername = ((String) updates.get("username")).toLowerCase();

      if (!newUsername.equals(targetUser.getUsername())) {
        boolean usernameTaken = userRepository.findByUsername(newUsername).isPresent();
        if (usernameTaken) {
          throw new ConflictException("Ce nom d'utilisateur est déjà utilisé");
        }
        targetUser.setUsername(newUsername);
      }
    }

    if (updates.containsKey("role") && currentUser.getRole().equals(UserRole.ROLE_ADMIN)) {
      try {
        targetUser.setRole(UserRole.valueOf((String) updates.get("role")));
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("Invalid role");
      }
    }

    userRepository.save(targetUser);
    return new UserRegisterDto(targetUser);
  }

  @Override
  public UserFullDto updateUserFull(int id, UserFullDto updatedData, User currentUser) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    if (!currentUser.getRole().equals(UserRole.ROLE_ADMIN) && currentUser.getId() != user.getId()) {
      throw new ForbiddenException("Access denied");
    }

    String newUsername = updatedData.getUsername().toLowerCase();
    if (!newUsername.equals(user.getUsername())) {
      boolean usernameTaken = userRepository.findByUsername(newUsername).isPresent();
      if (usernameTaken) {
        throw new ConflictException("Ce nom d'utilisateur est déjà utilisé");
      }
      user.setUsername(newUsername);
    }

    if (currentUser.getRole().equals(UserRole.ROLE_ADMIN)) {
      try {
        user.setRole(UserRole.valueOf(updatedData.getRole()));
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("Invalid role");
      }
    }

    // Mise à jour des adresses
    if (updatedData.getAddresses() != null) {
      user.getAddresses().clear();
      updatedData.getAddresses().forEach(addressDto -> {
        Address address = addressRepository.findById(Long.valueOf(addressDto.getId()))
            .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (address.getUser().getId() != user.getId() &&
            !currentUser.getRole().equals(UserRole.ROLE_ADMIN)) {
          throw new ForbiddenException("Access denied to one of the addresses");
        }

        address.setStreet(addressDto.getStreet());
        address.setCity(addressDto.getCity());
        address.setPostalCode(addressDto.getPostalCode());
        address.setCountry(addressDto.getCountry());
      });
    }

    userRepository.save(user);
    return new UserFullDto(user);
  }

  @Override
  public Map<String, Boolean> deleteUser(int id, User currentUser) {
    User targetUser = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    if (!currentUser.getRole().equals(UserRole.ROLE_ADMIN) && currentUser.getId() != targetUser.getId()) {
      throw new ForbiddenException("Access denied");
    }

    userRepository.delete(targetUser);
    return Map.of("success", true);
  }
}
