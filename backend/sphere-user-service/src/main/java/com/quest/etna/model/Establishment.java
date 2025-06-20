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

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private EstablishmentType type;

  @OneToMany(mappedBy = "establishment")
  private List<Classroom> classrooms;

  @OneToMany(mappedBy = "establishment")
  private List<User> users;

  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "address_id")
  private Address address;

  @OneToMany(mappedBy = "establishment", cascade = CascadeType.ALL)
  private List<EstablishmentUser> managers;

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

  public Address getAddress() {
    return address;
  }

  public void setAddress(Address address) {
    this.address = address;
  }

  public List<EstablishmentUser> getManagers() {
    return managers;
  }

  public void setManagers(List<EstablishmentUser> managers) {
    this.managers = managers;
  }

  public EstablishmentType getType() {
    return type;
  }

  public void setType(EstablishmentType type) {
    this.type = type;
  }
}