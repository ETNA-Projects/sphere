package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ClassroomDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("className")
  private String className;

  @JsonProperty("establishmentId")
  private int establishmentId;

  @JsonProperty("mainTeacherId")
  private Integer mainTeacherId;

  // Constructeurs
  public ClassroomDto() {
  }

  public ClassroomDto(int id, String className, int establishmentId, Integer mainTeacherId) {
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

  public int getEstablishmentId() {
    return establishmentId;
  }

  public void setEstablishmentId(int establishmentId) {
    this.establishmentId = establishmentId;
  }

  public Integer getMainTeacherId() {
    return mainTeacherId;
  }

  public void setMainTeacherId(Integer mainTeacherId) {
    this.mainTeacherId = mainTeacherId;
  }
}