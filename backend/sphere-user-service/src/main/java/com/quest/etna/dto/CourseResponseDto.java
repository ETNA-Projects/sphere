package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CourseResponseDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("courseName")
  private String courseName;

  @JsonProperty("classroomName")
  private String classroomName;

  @JsonProperty("teacherUsername")
  private String teacherUsername;

  // Constructeurs
  public CourseResponseDto() {
  }

  public CourseResponseDto(int id, String courseName, String classroomName, String teacherUsername) {
    this.id = id;
    this.courseName = courseName;
    this.classroomName = classroomName;
    this.teacherUsername = teacherUsername;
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

  public String getClassroomName() {
    return classroomName;
  }

  public void setClassroomName(String classroomName) {
    this.classroomName = classroomName;
  }

  public String getTeacherUsername() {
    return teacherUsername;
  }

  public void setTeacherUsername(String teacherUsername) {
    this.teacherUsername = teacherUsername;
  }
}