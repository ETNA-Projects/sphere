package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ChapterResponseDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("chapterName")
  private String chapterName;

  @JsonProperty("courseName")
  private String courseName;

  // Constructeurs
  public ChapterResponseDto() {
  }

  public ChapterResponseDto(int id, String chapterName, String courseName) {
    this.id = id;
    this.chapterName = chapterName;
    this.courseName = courseName;
  }

  // Getters et Setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getChapterName() {
    return chapterName;
  }

  public void setChapterName(String chapterName) {
    this.chapterName = chapterName;
  }

  public String getCourseName() {
    return courseName;
  }

  public void setCourseName(String courseName) {
    this.courseName = courseName;
  }
}