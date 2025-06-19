package com.quest.etna.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "establishment")
public class Establishment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(nullable = false, length = 255)
  private String name;

  @OneToMany(mappedBy = "establishment")
  private List<Classroom> classrooms;

  @OneToMany(mappedBy = "establishment")
  private List<User> users;

  // Getters and setters
  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<Classroom> getClasses() {
    return classrooms;
  }

  public void setClasses(List<Classroom> classrooms) {
    this.classrooms = classrooms;
  }

  public List<User> getUsers() {
    return users;
  }

  public void setUsers(List<User> users) {
    this.users = users;
  }
}