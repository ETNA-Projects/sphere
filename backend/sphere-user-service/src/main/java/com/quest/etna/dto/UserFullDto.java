package com.quest.etna.dto;

import java.util.List;
import java.util.Objects;

import com.quest.etna.model.User;

public class UserFullDto {
  private int id;
  private String username;
  private String role;
  private List<AddressDto> addresses;
  private EstablishmentResponseDto establishment;

  public UserFullDto() {
  }

  public UserFullDto(User user) {
    this.id = user.getId();
    this.username = user.getUsername();
    this.role = user.getRole().name();
    this.addresses = user.getAddresses().stream().map(AddressDto::new).toList();

    // Mapper l'établissement si présent
    if (user.getEstablishment() != null) {
      EstablishmentResponseDto estDto = new EstablishmentResponseDto();
      estDto.setId(user.getEstablishment().getId());
      estDto.setName(user.getEstablishment().getName());
      estDto.setType(user.getEstablishment().getType().name());
      this.establishment = estDto;
    } else {
      this.establishment = null;
    }
  }

  // Getters
  public int getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public String getRole() {
    return role;
  }

  public List<AddressDto> getAddresses() {
    return addresses;
  }

  public EstablishmentResponseDto getEstablishment() {
    return establishment;
  }

  // Setters
  public void setId(int id) {
    this.id = id;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setRole(String role) {
    this.role = role;
  }

  public void setAddresses(List<AddressDto> addresses) {
    this.addresses = addresses;
  }

  public void setEstablishment(EstablishmentResponseDto establishment) {
    this.establishment = establishment;
  }

  @Override
  public String toString() {
    return "UserFullDto{" +
        "id=" + id +
        ", username='" + username + '\'' +
        ", role='" + role + '\'' +
        ", addresses=" + addresses +
        ", establishment=" + establishment +
        '}';
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
    UserFullDto that = (UserFullDto) o;
    return id == that.id &&
        Objects.equals(username, that.username) &&
        Objects.equals(role, that.role) &&
        Objects.equals(addresses, that.addresses) &&
        Objects.equals(establishment, that.establishment);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, username, role, addresses, establishment);
  }
}
