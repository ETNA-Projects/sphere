package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ClassroomResponseDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("className")
  private String className;

  @JsonProperty("establishmentName")
  private String establishmentName;

  @JsonProperty("mainTeacherUsername")
  private String mainTeacherUsername;

  @JsonProperty("classLevel")
  private String classLevel;

  @JsonProperty("studentUsernames")
  private List<String> studentUsernames;

  @JsonProperty("courseNames")
  private List<String> courseNames;

  // Constructeurs
  public ClassroomResponseDto() {
  }

  public ClassroomResponseDto(int id, String className, String establishmentName, String mainTeacherUsername) {
    this.id = id;
    this.className = className;
    this.establishmentName = establishmentName;
    this.mainTeacherUsername = mainTeacherUsername;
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

  public String getEstablishmentName() {
    return establishmentName;
  }

  public void setEstablishmentName(String establishmentName) {
    this.establishmentName = establishmentName;
  }

  public String getMainTeacherUsername() {
    return mainTeacherUsername;
  }

  public void setMainTeacherUsername(String mainTeacherUsername) {
    this.mainTeacherUsername = mainTeacherUsername;
  }

  public String getClassLevel() {
    return classLevel;
  }

  public void setClassLevel(String classLevel) {
    this.classLevel = classLevel;
  }

  public List<String> getStudentUsernames() {
    return studentUsernames;
  }

  public void setStudentUsernames(List<String> studentUsernames) {
    this.studentUsernames = studentUsernames;
  }

  public List<String> getCourseNames() {
    return courseNames;
  }

  public void setCourseNames(List<String> courseNames) {
    this.courseNames = courseNames;
  }
}