package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class EstablishmentDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("name")
  private String name;

  // Constructeurs
  public EstablishmentDto() {
  }

  public EstablishmentDto(int id, String name) {
    this.id = id;
    this.name = name;
  }

  // Getters et Setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}