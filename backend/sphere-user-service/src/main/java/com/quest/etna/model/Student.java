package com.quest.etna.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "student")
public class Student extends User {
  @Column(name = "student_number", length = 50)
  private String studentNumber;

  @Column(name = "birth_date")
  private LocalDate birthDate;

  @Column(name = "parent_contact", length = 255)
  private String parentContact;

  @ManyToOne
  @JoinColumn(name = "classroom_id")
  private Classroom classroom;

  public Classroom getClassroom() {
    return classroom;
  }

  public void setClassroom(Classroom classroom) {
    this.classroom = classroom;
  }

  public String getStudentNumber() {
    return studentNumber;
  }

  public void setStudentNumber(String studentNumber) {
    this.studentNumber = studentNumber;
  }

  public java.time.LocalDate getBirthDate() {
    return birthDate;
  }

  public void setBirthDate(java.time.LocalDate birthDate) {
    this.birthDate = birthDate;
  }

  public String getParentContact() {
    return parentContact;
  }

  public void setParentContact(String parentContact) {
    this.parentContact = parentContact;
  }

  // Getters et setters
}