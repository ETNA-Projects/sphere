package com.quest.etna.dto;

import java.util.List;
import java.util.Objects;

import com.quest.etna.model.User;

public class UserFullDto {
  private int id;
  private String username;
  private String role;
  private List<AddressDto> addresses;

  public UserFullDto() {
  }

  public UserFullDto(User user) {
    this.id = user.getId();
    this.username = user.getUsername();
    this.role = user.getRole().name();
    this.addresses = user.getAddresses().stream().map(AddressDto::new).toList();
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

  @Override
  public String toString() {
    return "UserFullDto{" +
        "id=" + id +
        ", username='" + username + '\'' +
        ", role='" + role + '\'' +
        ", addresses=" + addresses +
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
        Objects.equals(addresses, that.addresses);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, username, role, addresses);
  }
}
