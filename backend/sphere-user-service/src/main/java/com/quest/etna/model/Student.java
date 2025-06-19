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

  // Getters et setters
}