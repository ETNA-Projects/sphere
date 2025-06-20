package com.quest.etna.dto;

import java.time.LocalDateTime;

public class TeacherRequestDto {
  private int id;
  private String username;
  private String employeeNumber;
  private String specialization;
  private LocalDateTime hireDate;
  private Integer establishmentId;

  public TeacherRequestDto() {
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

  public String getEmployeeNumber() {
    return employeeNumber;
  }

  public void setEmployeeNumber(String employeeNumber) {
    this.employeeNumber = employeeNumber;
  }

  public String getSpecialization() {
    return specialization;
  }

  public void setSpecialization(String specialization) {
    this.specialization = specialization;
  }

  public LocalDateTime getHireDate() {
    return hireDate;
  }

  public void setHireDate(LocalDateTime hireDate) {
    this.hireDate = hireDate;
  }

  public Integer getEstablishmentId() {
    return establishmentId;
  }

  public void setEstablishmentId(Integer establishmentId) {
    this.establishmentId = establishmentId;
  }
}