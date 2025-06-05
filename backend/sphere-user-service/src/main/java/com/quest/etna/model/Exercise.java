package com.quest.etna.model;

import jakarta.persistence.*;

@Entity
@Table(name = "exercise")
public class Exercise extends Content {
  @Column(name = "general_statement", length = 1024)
  private String generalStatement;

  // Add exercise-specific attributes if needed

  // Getters and setters
  public String getGeneralStatement() {
    return generalStatement;
  }

  public void setGeneralStatement(String generalStatement) {
    this.generalStatement = generalStatement;
  }
}