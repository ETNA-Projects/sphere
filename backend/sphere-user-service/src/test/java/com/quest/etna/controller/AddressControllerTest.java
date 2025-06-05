package com.quest.etna.controller;

import com.quest.etna.dto.AddressDto;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.service.AddressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AddressControllerTest {

  @InjectMocks
  private AddressController addressController;

  @Mock
  private AddressService addressService;

  @Mock
  private Authentication authentication;

  private User mockUser;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    mockUser = new User();
    mockUser.setId(1);
    mockUser.setUsername("testuser");
    mockUser.setRole(UserRole.ROLE_STUDENT);
  }

  @Test
  void testGetAllAddresses_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    AddressDto address = new AddressDto();
    address.setId(1);
    address.setStreet("123 Test Street");
    address.setCity("Test City");
    List<AddressDto> expected = List.of(address);
    when(addressService.getAll(mockUser)).thenReturn(expected);

    // When
    ResponseEntity<List<AddressDto>> response = addressController.getAll(authentication);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(expected, response.getBody());
    verify(addressService).getAll(mockUser);
  }

  @Test
  void testGetAllAddresses_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    // Simule une exception si l'utilisateur est null
    when(addressService.getAll(isNull())).thenThrow(new NullPointerException());

    // When / Then
    assertThrows(NullPointerException.class, () -> {
      addressController.getAll(authentication);
    });
  }

  @Test
  void testGetById_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    AddressDto expected = new AddressDto();
    expected.setId(1);
    expected.setStreet("123 Test Street");
    when(addressService.getById(1L, mockUser)).thenReturn(expected);

    // When
    ResponseEntity<AddressDto> response = addressController.getById(1L, authentication);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(expected, response.getBody());
    verify(addressService).getById(1L, mockUser);
  }

  @Test
  void testGetById_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    // Simule une exception si l'utilisateur est null
    when(addressService.getById(anyLong(), isNull())).thenThrow(new NullPointerException());

    // When / Then
    assertThrows(NullPointerException.class, () -> {
      addressController.getById(1L, authentication);
    });
  }

  @Test
  void testCreateAddress_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    AddressDto input = new AddressDto();
    input.setStreet("456 New Street");
    input.setCity("New City");

    AddressDto saved = new AddressDto();
    saved.setId(2);
    saved.setStreet("456 New Street");
    saved.setCity("New City");

    when(addressService.create(input, mockUser)).thenReturn(saved);

    // When
    ResponseEntity<AddressDto> response = addressController.create(input, authentication);

    // Then
    assertEquals(201, response.getStatusCode().value());
    assertEquals(saved, response.getBody());
    verify(addressService).create(input, mockUser);
  }

  @Test
  void testCreateAddress_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    AddressDto input = new AddressDto();
    input.setStreet("456 New Street");
    input.setCity("New City");
    when(addressService.create(any(AddressDto.class), isNull())).thenThrow(new NullPointerException());

    // When / Then
    assertThrows(NullPointerException.class, () -> {
      addressController.create(input, authentication);
    });
  }

  @Test
  void testUpdateAddress_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    Map<String, Object> updates = Map.of("city", "Paris");
    AddressDto updated = new AddressDto();
    updated.setId(1);
    updated.setCity("Paris");
    when(addressService.update(1L, updates, mockUser)).thenReturn(updated);

    // When
    ResponseEntity<AddressDto> response = addressController.update(1L, updates, authentication);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(updated, response.getBody());
    verify(addressService).update(1L, updates, mockUser);
  }

  @Test
  void testUpdateAddress_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    Map<String, Object> updates = Map.of("city", "Paris");
    // Simuler une exception si l'utilisateur est null
    when(addressService.update(anyLong(), anyMap(), isNull())).thenThrow(new NullPointerException());

    // When / Then
    assertThrows(NullPointerException.class, () -> {
      addressController.update(1L, updates, authentication);
    });
  }

  @Test
  void testDeleteAddress_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    Map<String, Boolean> result = Map.of("success", true);
    when(addressService.delete(1L, mockUser)).thenReturn(result);

    ResponseEntity<Map<String, Boolean>> response = addressController.delete(1L, authentication);

    assertEquals(200, response.getStatusCode().value());
    assertEquals(result, response.getBody());
  }

  @Test
  void testDeleteAddress_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    // Simuler une exception si l'utilisateur est null
    when(addressService.delete(anyLong(), isNull())).thenThrow(new NullPointerException());

    // When / Then
    assertThrows(NullPointerException.class, () -> {
      addressController.delete(1L, authentication);
    });
  }

}