package com.quest.etna.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "teacher")
public class Teacher extends User {
  @Column(name = "employee_number", length = 50)
  private String employeeNumber;

  @Column(name = "specialization", length = 100)
  private String specialization;

  @Column(name = "hire_date")
  private LocalDateTime hireDate;

  @OneToMany(mappedBy = "mainTeacher")
  private List<Classroom> mainClassrooms;

  @OneToMany(mappedBy = "teacher")
  private List<Course> courses;

  // Getters et setters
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
}