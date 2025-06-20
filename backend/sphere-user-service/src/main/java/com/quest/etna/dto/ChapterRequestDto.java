package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ChapterRequestDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("chapterName")
  private String chapterName;

  @JsonProperty("courseId")
  private int courseId;

  // Constructeurs
  public ChapterRequestDto() {
  }

  public ChapterRequestDto(int id, String chapterName, int courseId) {
    this.id = id;
    this.chapterName = chapterName;
    this.courseId = courseId;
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

  public int getCourseId() {
    return courseId;
  }

  public void setCourseId(int courseId) {
    this.courseId = courseId;
  }
}