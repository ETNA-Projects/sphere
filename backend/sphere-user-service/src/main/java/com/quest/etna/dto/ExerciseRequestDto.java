package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class ExerciseRequestDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("title")
  private String title;

  @JsonProperty("description")
  private String description;

  @JsonProperty("generalStatement")
  private String generalStatement;

  @JsonProperty("chapterId")
  private int chapterId;

  @JsonProperty("creatorId")
  private Integer creatorId;

  @JsonProperty("createdAt")
  private LocalDateTime createdAt;

  // Constructeurs
  public ExerciseRequestDto() {
  }

  // Getters et Setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getGeneralStatement() {
    return generalStatement;
  }

  public void setGeneralStatement(String generalStatement) {
    this.generalStatement = generalStatement;
  }

  public int getChapterId() {
    return chapterId;
  }

  public void setChapterId(int chapterId) {
    this.chapterId = chapterId;
  }

  public Integer getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(Integer creatorId) {
    this.creatorId = creatorId;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }
}