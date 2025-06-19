package com.quest.etna.model;

import jakarta.persistence.*;

@Entity
@Table(name = "quiz")
public class Quiz extends Content {

  @Lob
  @Column(name = "content_data", columnDefinition = "TEXT")
  private String contentData; // Stockage JSONB sous forme de String

  public String getContentData() {
    return contentData;
  }

  public void setContentData(String contentData) {
    this.contentData = contentData;
  }
}