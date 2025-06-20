package com.quest.etna.dto;

import java.time.LocalDate;

public class StudentRequestDto {
  private int id;
  private String username;
  private String studentNumber;
  private LocalDate birthDate;
  private String parentContact;
  private Integer classroomId;
  private Integer establishmentId;

  public StudentRequestDto() {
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

  public String getStudentNumber() {
    return studentNumber;
  }

  public void setStudentNumber(String studentNumber) {
    this.studentNumber = studentNumber;
  }

  public LocalDate getBirthDate() {
    return birthDate;
  }

  public void setBirthDate(LocalDate birthDate) {
    this.birthDate = birthDate;
  }

  public String getParentContact() {
    return parentContact;
  }

  public void setParentContact(String parentContact) {
    this.parentContact = parentContact;
  }

  public Integer getClassroomId() {
    return classroomId;
  }

  public void setClassroomId(Integer classroomId) {
    this.classroomId = classroomId;
  }

  public Integer getEstablishmentId() {
    return establishmentId;
  }

  public void setEstablishmentId(Integer establishmentId) {
    this.establishmentId = establishmentId;
  }
}