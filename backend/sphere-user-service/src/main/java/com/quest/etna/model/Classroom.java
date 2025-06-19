package com.quest.etna.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "classroom")
public class Classroom {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "class_name", nullable = false, length = 100)
  private String className;

  @ManyToOne
  @JoinColumn(name = "establishment_id")
  private Establishment establishment;

  @ManyToOne
  @JoinColumn(name = "main_teacher_id")
  private Teacher mainTeacher;

  @OneToMany(mappedBy = "classroom")
  private List<Student> students;

  @OneToMany(mappedBy = "classroom")
  private List<Course> courses;

  // Getters and setters
  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getClassName() {
    return className;
  }

  public void setClassName(String className) {
    this.className = className;
  }

  public Establishment getEstablishment() {
    return establishment;
  }

  public void setEstablishment(Establishment establishment) {
    this.establishment = establishment;
  }

  public Teacher getMainTeacher() {
    return mainTeacher;
  }

  public void setMainTeacher(Teacher mainTeacher) {
    this.mainTeacher = mainTeacher;
  }

  public List<Student> getStudents() {
    return students;
  }

  public void setStudents(List<Student> students) {
    this.students = students;
  }

  public List<Course> getCourses() {
    return courses;
  }

  public void setCourses(List<Course> courses) {
    this.courses = courses;
  }
}