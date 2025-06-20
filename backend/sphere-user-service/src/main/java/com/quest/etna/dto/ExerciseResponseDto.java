package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class ExerciseResponseDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("title")
  private String title;

  @JsonProperty("description")
  private String description;

  @JsonProperty("generalStatement")
  private String generalStatement;

  @JsonProperty("chapterName")
  private String chapterName;

  @JsonProperty("creatorUsername")
  private String creatorUsername;

  @JsonProperty("createdAt")
  private LocalDateTime createdAt;

  // Constructeurs
  public ExerciseResponseDto() {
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

  public String getChapterName() {
    return chapterName;
  }

  public void setChapterName(String chapterName) {
    this.chapterName = chapterName;
  }

  public String getCreatorUsername() {
    return creatorUsername;
  }

  public void setCreatorUsername(String creatorUsername) {
    this.creatorUsername = creatorUsername;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }
}