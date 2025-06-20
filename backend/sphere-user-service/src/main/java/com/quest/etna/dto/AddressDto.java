package com.quest.etna.dto;

import java.util.Objects;

import com.quest.etna.model.Address;

public class AddressDto {
  private int id;
  private String street;
  private String postalCode;
  private String city;
  private String country;
  private Integer userId;
  private Integer establishmentId;
  private java.time.LocalDateTime creationDate;
  private java.time.LocalDateTime updatedDate;

  public AddressDto() {
  }

  public AddressDto(Address address) {
    this.id = address.getId();
    this.street = address.getStreet();
    this.postalCode = address.getPostalCode();
    this.city = address.getCity();
    this.country = address.getCountry();
    this.creationDate = address.getCreationDate();
    this.updatedDate = address.getUpdatedDate();
    this.userId = address.getUser() != null ? address.getUser().getId() : null;
    this.establishmentId = address.getEstablishment() != null ? address.getEstablishment().getId() : null;
  }

  // Getters

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getStreet() {
    return street;
  }

  public void setStreet(String street) {
    this.street = street;
  }

  public String getPostalCode() {
    return postalCode;
  }

  // Setters
  public void setPostalCode(String postalCode) {
    this.postalCode = postalCode;
  }

  public String getCity() {
    return city;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public String getCountry() {
    return country;
  }

  public void setCountry(String country) {
    this.country = country;
  }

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

  public java.time.LocalDateTime getCreationDate() {
    return creationDate;
  }

  public void setCreationDate(java.time.LocalDateTime creationDate) {
    this.creationDate = creationDate;
  }

  public java.time.LocalDateTime getUpdatedDate() {
    return updatedDate;
  }

  public void setUpdatedDate(java.time.LocalDateTime updatedDate) {
    this.updatedDate = updatedDate;
  }

  @Override
  public String toString() {
    return "AddressDto{" +
        "id=" + id +
        ", street='" + street + '\'' +
        ", postalCode='" + postalCode + '\'' +
        ", city='" + city + '\'' +
        ", country='" + country + '\'' +
        ", userId=" + userId +
        ", establishmentId=" + establishmentId +
        ", creationDate=" + creationDate +
        ", updatedDate=" + updatedDate +
        '}';
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
    AddressDto that = (AddressDto) o;
    return Objects.equals(id, that.id) &&
        Objects.equals(street, that.street) &&
        Objects.equals(postalCode, that.postalCode) &&
        Objects.equals(city, that.city) &&
        Objects.equals(country, that.country) &&
        Objects.equals(userId, that.userId) &&
        Objects.equals(establishmentId, that.establishmentId) &&
        Objects.equals(creationDate, that.creationDate) &&
        Objects.equals(updatedDate, that.updatedDate);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, street, postalCode, city, country, userId, establishmentId, creationDate, updatedDate);
  }
}
