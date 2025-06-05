package com.quest.etna.model;

import jakarta.persistence.*;

@Entity
@Table(name = "document")
public class Document extends Content {
  @Column(name = "file_name", nullable = false, length = 255)
  private String fileName;

  @Column(name = "storage_url", nullable = false, length = 500)
  private String storageUrl;

  // Getters and setters
  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public String getStorageUrl() {
    return storageUrl;
  }

  public void setStorageUrl(String storageUrl) {
    this.storageUrl = storageUrl;
  }
}