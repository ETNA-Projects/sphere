package com.quest.etna.service;

import com.quest.etna.dto.AddressDto;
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

class AddressServiceTest {

  @InjectMocks
  private AddressService addressService;

  @Mock
  private AddressRepository addressRepository;

  @Mock
  private UserRepository userRepository;

  private User user;
  private User admin;
  private Address address;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    user = new User();
    user.setId(1);
    user.setUsername("user");
    user.setRole(UserRole.ROLE_STUDENT);

    admin = new User();
    admin.setId(2);
    admin.setUsername("admin");
    admin.setRole(UserRole.ROLE_ADMIN);

    address = new Address();
    address.setId(1);
    address.setStreet("123 Main St");
    address.setPostalCode("75001");
    address.setCity("Paris");
    address.setCountry("France");
    address.setUser(user);
  }

  @Test
  void testGetAll_AsUser() {
    when(addressRepository.findByUser(user)).thenReturn(List.of(address));
    List<AddressDto> result = addressService.getAll(user);
    assertEquals(1, result.size());
    assertEquals("123 Main St", result.get(0).getStreet());
    verify(addressRepository).findByUser(user);
    verify(addressRepository, never()).findAll();
  }

  @Test
  void testGetAll_AsAdmin() {
    when(addressRepository.findAll()).thenReturn(List.of(address));
    List<AddressDto> result = addressService.getAll(admin);
    assertEquals(1, result.size());
    assertEquals("123 Main St", result.get(0).getStreet());
    verify(addressRepository).findAll();
    verify(addressRepository, never()).findByUser(any());
  }

  @Test
  void testGetById_Owner() {
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    AddressDto dto = addressService.getById(1L, user);
    assertEquals(address.getStreet(), dto.getStreet());
  }

  @Test
  void testGetById_Admin() {
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    AddressDto dto = addressService.getById(1L, admin);
    assertEquals(address.getStreet(), dto.getStreet());
  }

  @Test
  void testGetById_NotFound() {
    when(addressRepository.findById(2L)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> addressService.getById(2L, admin));
  }

  @Test
  void testGetById_Forbidden() {
    User otherUser = new User();
    otherUser.setId(999);
    otherUser.setUsername("other");
    otherUser.setRole(UserRole.ROLE_STUDENT);

    address.setUser(otherUser);
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    assertThrows(ForbiddenException.class, () -> addressService.getById(1L, user));
  }

  @Test
  void testCreate_Success() {
    AddressDto dto = new AddressDto();
    dto.setStreet("New St");
    dto.setPostalCode("75002");
    dto.setCity("Paris");
    dto.setCountry("France");
    dto.setUserId(user.getId());

    when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
    ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
    when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> {
      Address a = invocation.getArgument(0);
      a.setId(100);
      return a;
    });

    AddressDto result = addressService.create(dto, admin);
    assertEquals("New St", result.getStreet());
    assertEquals("Paris", result.getCity());
    verify(addressRepository).save(captor.capture());
    assertEquals(user, captor.getValue().getUser());
  }

  @Test
  void testCreate_UserNotFound() {
    AddressDto dto = new AddressDto();
    dto.setUserId(999);
    when(userRepository.findById(999)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> addressService.create(dto, admin));
  }

  @Test
  void testUpdate_Owner() {
    Map<String, Object> updates = Map.of("city", "Lyon");
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    when(addressRepository.save(any())).then(AdditionalAnswers.returnsFirstArg());

    AddressDto result = addressService.update(1L, updates, user);
    assertEquals("Lyon", result.getCity());
    verify(addressRepository).save(address);
  }

  @Test
  void testUpdate_Admin() {
    Map<String, Object> updates = Map.of("city", "Lyon");
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    when(addressRepository.save(any())).then(AdditionalAnswers.returnsFirstArg());

    AddressDto result = addressService.update(1L, updates, admin);
    assertEquals("Lyon", result.getCity());
  }

  @Test
  void testUpdate_Forbidden() {
    User otherUser = new User();
    otherUser.setId(999);
    otherUser.setRole(UserRole.ROLE_STUDENT);
    address.setUser(otherUser);

    Map<String, Object> updates = Map.of("city", "Lyon");
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    assertThrows(ForbiddenException.class, () -> addressService.update(1L, updates, user));
  }

  @Test
  void testUpdate_NotFound() {
    Map<String, Object> updates = Map.of("city", "Lyon");
    when(addressRepository.findById(100L)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> addressService.update(100L, updates, admin));
  }

  @Test
  void testDelete_Owner() {
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    Map<String, Boolean> result = addressService.delete(1L, user);
    assertEquals(Map.of("success", true), result);
    verify(addressRepository).delete(address);
  }

  @Test
  void testDelete_Admin() {
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    Map<String, Boolean> result = addressService.delete(1L, admin);
    assertEquals(Map.of("success", true), result);
  }

  @Test
  void testDelete_Forbidden() {
    User otherUser = new User();
    otherUser.setId(999);
    otherUser.setRole(UserRole.ROLE_STUDENT);
    address.setUser(otherUser);
    when(addressRepository.findById(1L)).thenReturn(Optional.of(address));
    assertThrows(ForbiddenException.class, () -> addressService.delete(1L, user));
  }

  @Test
  void testDelete_NotFound() {
    when(addressRepository.findById(100L)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> addressService.delete(100L, admin));
  }
}