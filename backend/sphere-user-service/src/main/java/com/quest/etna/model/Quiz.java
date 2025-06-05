package com.quest.etna.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "quiz")
public class Quiz extends Content {
  @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<QuizQuestion> questions;

  // Add quiz-specific attributes if needed

  // Getters and setters
  public List<QuizQuestion> getQuestions() {
    return questions;
  }

  public void setQuestions(List<QuizQuestion> questions) {
    this.questions = questions;
  }
}