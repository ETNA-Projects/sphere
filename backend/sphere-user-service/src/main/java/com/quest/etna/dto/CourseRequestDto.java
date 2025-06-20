package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CourseRequestDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("courseName")
  private String courseName;

  @JsonProperty("classroomId")
  private int classroomId;

  @JsonProperty("teacherId")
  private Integer teacherId;

  // Constructeurs
  public CourseRequestDto() {
  }

  public CourseRequestDto(int id, String courseName, int classroomId, Integer teacherId) {
    this.id = id;
    this.courseName = courseName;
    this.classroomId = classroomId;
    this.teacherId = teacherId;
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

  public Integer getTeacherId() {
    return teacherId;
  }

  public void setTeacherId(Integer teacherId) {
    this.teacherId = teacherId;
  }
}