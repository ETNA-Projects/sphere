package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CourseDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("courseName")
  private String courseName;

  @JsonProperty("classroomId")
  private int classroomId;

  @JsonProperty("creatorId")
  private Integer creatorId;

  // Constructeurs
  public CourseDto() {
  }

  public CourseDto(int id, String courseName, int classroomId, Integer creatorId) {
    this.id = id;
    this.courseName = courseName;
    this.classroomId = classroomId;
    this.creatorId = creatorId;
  }

  // Getters et Setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getCourseName() {
    return courseName;
  }

  public void setCourseName(String courseName) {
    this.courseName = courseName;
  }

  public int getClassroomId() {
    return classroomId;
  }

  public void setClassroomId(int classroomId) {
    this.classroomId = classroomId;
  }

  public Integer getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(Integer creatorId) {
    this.creatorId = creatorId;
  }
}