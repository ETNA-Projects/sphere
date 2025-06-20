package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class EstablishmentResponseDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("name")
  private String name;

  @JsonProperty("type")
  private String type;

  @JsonProperty("address")
  private AddressDto address;

  @JsonProperty("managerUsernames")
  private List<String> managerUsernames;

  // Constructeurs
  public EstablishmentResponseDto() {
  }

  public EstablishmentResponseDto(int id, String name) {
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

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public AddressDto getAddress() {
    return address;
  }

  public void setAddress(AddressDto address) {
    this.address = address;
  }

  public List<String> getManagerUsernames() {
    return managerUsernames;
  }

  public void setManagerUsernames(List<String> managerUsernames) {
    this.managerUsernames = managerUsernames;
  }
}