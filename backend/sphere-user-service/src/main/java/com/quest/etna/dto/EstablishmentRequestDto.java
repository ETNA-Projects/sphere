package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class EstablishmentRequestDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("name")
  private String name;

  @JsonProperty("type")
  private String type;

  @JsonProperty("addressId")
  private Integer addressId;

  @JsonProperty("managerIds")
  private List<Integer> managerIds;

  // Constructeurs
  public EstablishmentRequestDto() {
  }

  public EstablishmentRequestDto(int id, String name) {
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

  public Integer getAddressId() {
    return addressId;
  }

  public void setAddressId(Integer addressId) {
    this.addressId = addressId;
  }

  public List<Integer> getManagerIds() {
    return managerIds;
  }

  public void setManagerIds(List<Integer> managerIds) {
    this.managerIds = managerIds;
  }
}