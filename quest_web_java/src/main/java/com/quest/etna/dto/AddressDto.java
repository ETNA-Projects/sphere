package com.quest.etna.dto;

import java.util.Objects;

import com.quest.etna.model.Address;

public class AddressDto {
  private int id;
  private String street;
  private String postalCode;
  private String city;
  private String country;
  private int userId;

  public AddressDto() {
  }

  public AddressDto(Address address) {
    this.id = address.getId();
    this.street = address.getStreet();
    this.postalCode = address.getPostalCode();
    this.city = address.getCity();
    this.country = address.getCountry();
    this.userId = address.getUser().getId();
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

  public int getUserId() {
    return userId;
  }

  public void setUserId(int userId) {
    this.userId = userId;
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
        '}';
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
    AddressDto that = (AddressDto) o;
    return id == that.id &&
        Objects.equals(street, that.street) &&
        Objects.equals(postalCode, that.postalCode) &&
        Objects.equals(city, that.city) &&
        Objects.equals(country, that.country) &&
        userId == that.userId;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, street, postalCode, city, country, userId);
  }
}
