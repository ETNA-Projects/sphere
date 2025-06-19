package com.quest.etna.model;

import jakarta.persistence.*;

@Entity
@Table(name = "exercise")
public class Exercise extends Content {
  @Column(name = "general_statement", length = 1024)
  private String generalStatement;

  @Lob
  @Column(name = "content_data", columnDefinition = "TEXT")
  private String contentData; // Stockage JSONB sous forme de String

  // Add exercise-specific attributes if needed
  @Column(name = "document_url")
  private String documentUrl; // Lien vers le document (ex: MinIO)

  // Getters and setters
  public String getGeneralStatement() {
    return generalStatement;
  }

  public void setGeneralStatement(String generalStatement) {
    this.generalStatement = generalStatement;
  }

  public String getContentData() {
    return contentData;
  }

  public void setContentData(String contentData) {
    this.contentData = contentData;
  }
}