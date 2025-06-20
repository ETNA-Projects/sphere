package com.quest.etna.dto;

import com.quest.etna.model.UserRole;

public class CreateUserDto {
  private String username;
  private String password;
  private UserRole role;
  private int establishmentId;

  public CreateUserDto() {
  }

  public CreateUserDto(String username, String password, UserRole role, int establishmentId) {
    this.username = username;
    this.password = password;
    this.role = role;
    this.establishmentId = establishmentId;
  }

  // Getters
  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }

  public UserRole getRole() {
    return role;
  }

  public int getEstablishmentId() {
    return establishmentId;
  }

  // Setters
  public void setUsername(String username) {
    this.username = username;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public void setRole(UserRole role) {
    this.role = role;
  }

  public void setEstablishmentId(int establishmentId) {
    this.establishmentId = establishmentId;
  }
}