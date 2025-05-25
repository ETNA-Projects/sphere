package com.quest.etna.service;

import com.quest.etna.dto.UserFullDto;
import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.exception.ConflictException;
import com.quest.etna.exception.ForbiddenException;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.model.Address;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.repositories.AddressRepository;
import com.quest.etna.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

  @InjectMocks
  private UserService userService;

  @Mock
  private UserRepository userRepository;

  @Mock
  private AddressRepository addressRepository;

  private User user;
  private User admin;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    user = new User();
    user.setId(1);
    user.setUsername("user");
    user.setRole(UserRole.ROLE_USER);
    user.setAddresses(new ArrayList<>());

    admin = new User();
    admin.setId(2);
    admin.setUsername("admin");
    admin.setRole(UserRole.ROLE_ADMIN);
  }

  @Test
  void testGetAllUsers() {
    User anotherUser = new User();
    anotherUser.setId(3);
    anotherUser.setUsername("another");
    anotherUser.setRole(UserRole.ROLE_USER);

    when(userRepository.findAll()).thenReturn(Arrays.asList(user, anotherUser));

    List<UserRegisterDto> result = userService.getAllUsers(admin);

    assertEquals(2, result.size());
    assertEquals("user", result.get(0).getUsername());
    assertEquals("another", result.get(1).getUsername());
    verify(userRepository).findAll();
  }

  @Test
  void testGetUserById_success() {
    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    UserRegisterDto dto = userService.getUserById(1);
    assertEquals("user", dto.getUsername());
  }

  @Test
  void testGetUserById_notFound() {
    when(userRepository.findById(10)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(10));
  }

  @Test
  void testGetUserFullById_success() {
    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    UserFullDto dto = userService.getUserFullById(1);
    assertEquals("user", dto.getUsername());
  }

  @Test
  void testGetUserFullById_notFound() {
    when(userRepository.findById(10)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> userService.getUserFullById(10));
  }

  @Test
  void testUpdateUser_asSelf() {
    Map<String, Object> updates = Map.of("username", "newuser");
    User updatedUser = new User();
    updatedUser.setId(1);
    updatedUser.setUsername("newuser");
    updatedUser.setRole(UserRole.ROLE_USER);

    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
    when(userRepository.save(any())).thenReturn(updatedUser);

    UserRegisterDto dto = userService.updateUser(1, updates, user);
    assertEquals("newuser", dto.getUsername());
  }

  @Test
  void testUpdateUser_asAdmin() {
    Map<String, Object> updates = Map.of("username", "updated", "role", "ROLE_ADMIN");
    User target = new User();
    target.setId(1);
    target.setUsername("user");
    target.setRole(UserRole.ROLE_USER);

    when(userRepository.findById(1)).thenReturn(Optional.of(target));
    when(userRepository.findByUsername("updated")).thenReturn(Optional.empty());
    when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    UserRegisterDto dto = userService.updateUser(1, updates, admin);
    assertEquals("updated", dto.getUsername());
    assertEquals(UserRole.ROLE_ADMIN, dto.getRole());
  }

  @Test
  void testUpdateUser_forbidden() {
    User anotherUser = new User();
    anotherUser.setId(3);
    anotherUser.setUsername("other");
    anotherUser.setRole(UserRole.ROLE_USER);

    when(userRepository.findById(3)).thenReturn(Optional.of(anotherUser));
    Map<String, Object> updates = Map.of("username", "test");

    assertThrows(ForbiddenException.class, () -> userService.updateUser(3, updates, user));
  }

  @Test
  void testUpdateUser_conflictUsername() {
    Map<String, Object> updates = Map.of("username", "taken");
    User takenUser = new User();
    takenUser.setId(10);
    takenUser.setUsername("taken");
    takenUser.setRole(UserRole.ROLE_USER);

    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(userRepository.findByUsername("taken")).thenReturn(Optional.of(takenUser));

    assertThrows(ConflictException.class, () -> userService.updateUser(1, updates, user));
  }

  @Test
  void testUpdateUser_invalidRole() {
    Map<String, Object> updates = Map.of("role", "NOT_A_ROLE");
    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    assertThrows(IllegalArgumentException.class, () -> userService.updateUser(1, updates, admin));
  }

  @Test
  void testUpdateUser_notFound() {
    Map<String, Object> updates = Map.of("username", "newuser");
    when(userRepository.findById(42)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> userService.updateUser(42, updates, admin));
  }

  @Test
  void testUpdateUserFull_asSelf_success() {
    UserFullDto incoming = new UserFullDto();
    incoming.setUsername("newuser");
    incoming.setAddresses(new ArrayList<>());

    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
    when(userRepository.save(any())).thenReturn(user);

    UserFullDto dto = userService.updateUserFull(1, incoming, user);
    assertEquals("newuser", dto.getUsername());
  }

  @Test
  void testUpdateUserFull_asAdmin_success() {
    UserFullDto incoming = new UserFullDto();
    incoming.setUsername("otheradmin");
    incoming.setRole("ROLE_ADMIN");
    incoming.setAddresses(new ArrayList<>());

    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(userRepository.findByUsername("otheradmin")).thenReturn(Optional.empty());
    when(userRepository.save(any())).thenReturn(user);

    UserFullDto dto = userService.updateUserFull(1, incoming, admin);
    assertEquals("otheradmin", dto.getUsername());
  }

  @Test
  void testUpdateUserFull_forbidden() {
    User anotherUser = new User();
    anotherUser.setId(3);
    anotherUser.setUsername("other");
    anotherUser.setRole(UserRole.ROLE_USER);

    UserFullDto incoming = new UserFullDto();
    incoming.setUsername("other");

    when(userRepository.findById(3)).thenReturn(Optional.of(anotherUser));

    assertThrows(ForbiddenException.class, () -> userService.updateUserFull(3, incoming, user));
  }

  @Test
  void testUpdateUserFull_conflictUsername() {
    UserFullDto incoming = new UserFullDto();
    incoming.setUsername("taken");

    User takenUser = new User();
    takenUser.setId(10);
    takenUser.setUsername("taken");

    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(userRepository.findByUsername("taken")).thenReturn(Optional.of(takenUser));

    assertThrows(ConflictException.class, () -> userService.updateUserFull(1, incoming, user));
  }

  @Test
  void testUpdateUserFull_invalidRole() {
    UserFullDto incoming = new UserFullDto();
    incoming.setUsername("user");
    incoming.setRole("NOT_A_ROLE");

    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(userRepository.findByUsername("user")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> userService.updateUserFull(1, incoming, admin));
  }

  @Test
  void testUpdateUserFull_addressForbidden() {
    UserFullDto incoming = new UserFullDto();
    incoming.setUsername("user");

    // address does not belong to user, and not admin
    com.quest.etna.dto.AddressDto addressDto = new com.quest.etna.dto.AddressDto();
    addressDto.setId(1);
    addressDto.setStreet("A");
    addressDto.setCity("B");
    addressDto.setPostalCode("C");
    addressDto.setCountry("D");
    incoming.setAddresses(List.of(addressDto));

    Address address = new Address();
    address.setId(1);
    User anotherUser = new User();
    anotherUser.setId(77);
    address.setUser(anotherUser);

    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(userRepository.findByUsername("user")).thenReturn(Optional.empty());
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));

    assertThrows(ForbiddenException.class, () -> userService.updateUserFull(1, incoming, user));
  }

  @Test
  void testUpdateUserFull_addressNotFound() {
    UserFullDto incoming = new UserFullDto();
    incoming.setUsername("user");

    com.quest.etna.dto.AddressDto addressDto = new com.quest.etna.dto.AddressDto();
    addressDto.setId(2);
    incoming.setAddresses(List.of(addressDto));

    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(userRepository.findByUsername("user")).thenReturn(Optional.empty());
    when(addressRepository.findById(2L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> userService.updateUserFull(1, incoming, user));
  }

  @Test
  void testUpdateUserFull_notFound() {
    UserFullDto incoming = new UserFullDto();
    incoming.setUsername("user");

    when(userRepository.findById(99)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> userService.updateUserFull(99, incoming, user));
  }

  @Test
  void testDeleteUser_asSelf_success() {
    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    Map<String, Boolean> result = userService.deleteUser(1, user);
    assertEquals(Map.of("success", true), result);
    verify(userRepository).delete(user);
  }

  @Test
  void testDeleteUser_asAdmin_success() {
    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    Map<String, Boolean> result = userService.deleteUser(1, admin);
    assertEquals(Map.of("success", true), result);
    verify(userRepository).delete(user);
  }

  @Test
  void testDeleteUser_forbidden() {
    User anotherUser = new User();
    anotherUser.setId(3);

    when(userRepository.findById(3)).thenReturn(Optional.of(anotherUser));
    assertThrows(ForbiddenException.class, () -> userService.deleteUser(3, user));
  }

  @Test
  void testDeleteUser_notFound() {
    when(userRepository.findById(88)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(88, admin));
  }
}