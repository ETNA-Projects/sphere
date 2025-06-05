package com.quest.etna.model;

import jakarta.persistence.*;

@Entity
@Table(name = "quiz_answer")
public class QuizAnswer {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  @Column(nullable = false, length = 1024)
  private String answerText;

  @Column(nullable = false)
  private boolean correct;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "question_id", nullable = false)
  private QuizQuestion question;

  // Getters and setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getAnswerText() {
    return answerText;
  }

  public void setAnswerText(String answerText) {
    this.answerText = answerText;
  }

  public boolean isCorrect() {
    return correct;
  }

  public void setCorrect(boolean correct) {
    this.correct = correct;
  }

  public QuizQuestion getQuestion() {
    return question;
  }

  public void setQuestion(QuizQuestion question) {
    this.question = question;
  }
}