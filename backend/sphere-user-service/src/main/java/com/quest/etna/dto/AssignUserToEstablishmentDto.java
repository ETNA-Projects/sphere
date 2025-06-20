package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AssignUserToEstablishmentDto {

  @JsonProperty("userId")
  private Integer userId;

  @JsonProperty("establishmentId")
  private Integer establishmentId;

  // Constructeurs
  public AssignUserToEstablishmentDto() {
  }

  public AssignUserToEstablishmentDto(Integer userId, Integer establishmentId) {
    this.userId = userId;
    this.establishmentId = establishmentId;
  }

  // Getters et Setters
  public Integer getUserId() {
    return userId;
  }

  public void setUserId(Integer userId) {
    this.userId = userId;
  }

  public Integer getEstablishmentId() {
    return establishmentId;
  }

  public void setEstablishmentId(Integer establishmentId) {
    this.establishmentId = establishmentId;
  }
}