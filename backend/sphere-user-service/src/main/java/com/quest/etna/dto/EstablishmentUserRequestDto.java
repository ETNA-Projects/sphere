package com.quest.etna.dto;

import java.time.LocalDateTime;

public class EstablishmentUserRequestDto {
  private int id;
  private String username;
  private String role;
  private Integer establishmentId;
  private LocalDateTime creationDate;

  public EstablishmentUserRequestDto() {
  }

  // Getters et setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getRole() {
    return role;
  }

  public void setRole(String role) {
    this.role = role;
  }

  public Integer getEstablishmentId() {
    return establishmentId;
  }

  public void setEstablishmentId(Integer establishmentId) {
    this.establishmentId = establishmentId;
  }

  public LocalDateTime getCreationDate() {
    return creationDate;
  }

  public void setCreationDate(LocalDateTime creationDate) {
    this.creationDate = creationDate;
  }
}