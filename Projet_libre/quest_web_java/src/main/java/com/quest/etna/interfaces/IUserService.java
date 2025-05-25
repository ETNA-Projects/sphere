package com.quest.etna.interfaces;

import java.util.List;
import java.util.Map;

import com.quest.etna.dto.UserFullDto;
import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.model.User;

/**
 * Interface for the UserService
 * 
 * @author Luis DOUDEAU
 */
public interface IUserService {

  /**
   * Get all users
   * 
   * @param currentUser
   * @return
   */
  List<UserRegisterDto> getAllUsers(User currentUser);

  /**
   * Get a user by id
   * 
   * @param id
   * @return UserRegisterDto
   */
  UserRegisterDto getUserById(int id);

  /**
   * Get a user full by id
   * 
   * @param id
   * @return UserFullDto
   */
  UserFullDto getUserFullById(int id);

  /**
   * Update a user
   * 
   * @param id
   * @param updates
   * @param currentUser
   * @return UserRegisterDto
   */
  UserRegisterDto updateUser(int id, Map<String, Object> updates, User currentUser);

  /**
   * Update a user full
   * 
   * @param id
   * @param updatedData
   * @param currentUser
   * @return UserFullDto
   */
  UserFullDto updateUserFull(int id, UserFullDto updatedData, User currentUser);

  /**
   * Delete a user
   * 
   * @param id
   * @param currentUser
   * @return Map<String, Boolean>
   */
  Map<String, Boolean> deleteUser(int id, User currentUser);
}
