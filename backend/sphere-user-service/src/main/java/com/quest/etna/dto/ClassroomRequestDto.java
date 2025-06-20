package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ClassroomRequestDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("className")
  private String className;

  @JsonProperty("establishmentId")
  private Integer establishmentId;

  @JsonProperty("mainTeacherId")
  private Integer mainTeacherId;

  @JsonProperty("classLevel")
  private String classLevel;

  @JsonProperty("studentIds")
  private java.util.List<Integer> studentIds;

  @JsonProperty("courseIds")
  private java.util.List<Integer> courseIds;

  // Constructeurs
  public ClassroomRequestDto() {
  }

  public ClassroomRequestDto(int id, String className, Integer establishmentId, Integer mainTeacherId) {
    this.id = id;
    this.className = className;
    this.establishmentId = establishmentId;
    this.mainTeacherId = mainTeacherId;
  }

  // Getters et Setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getClassName() {
    return className;
  }

  public void setClassName(String className) {
    this.className = className;
  }

  public Integer getEstablishmentId() {
    return establishmentId;
  }

  public void setEstablishmentId(Integer establishmentId) {
    this.establishmentId = establishmentId;
  }

  public Integer getMainTeacherId() {
    return mainTeacherId;
  }

  public void setMainTeacherId(Integer mainTeacherId) {
    this.mainTeacherId = mainTeacherId;
  }

  public String getClassLevel() {
    return classLevel;
  }

  public void setClassLevel(String classLevel) {
    this.classLevel = classLevel;
  }

  public java.util.List<Integer> getStudentIds() {
    return studentIds;
  }

  public void setStudentIds(java.util.List<Integer> studentIds) {
    this.studentIds = studentIds;
  }

  public java.util.List<Integer> getCourseIds() {
    return courseIds;
  }

  public void setCourseIds(java.util.List<Integer> courseIds) {
    this.courseIds = courseIds;
  }
}