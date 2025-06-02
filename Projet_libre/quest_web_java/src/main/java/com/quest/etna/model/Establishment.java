package com.quest.etna.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "establishment")
public class Establishment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  @Column(nullable = false, length = 255)
  private String name;

  @OneToMany(mappedBy = "establishment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<Classroom> classes;

  // Getters and setters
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

  public List<Classroom> getClasses() {
    return classes;
  }

  public void setClasses(List<Classroom> classes) {
    this.classes = classes;
  }
}