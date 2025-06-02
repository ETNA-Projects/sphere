package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class QuizAnswerDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("answerText")
  private String answerText;

  @JsonProperty("correct")
  private boolean correct;

  @JsonProperty("questionId")
  private int questionId;

  // Constructeurs
  public QuizAnswerDto() {
  }

  public QuizAnswerDto(int id, String answerText, boolean correct, int questionId) {
    this.id = id;
    this.answerText = answerText;
    this.correct = correct;
    this.questionId = questionId;
  }

  // Getters et Setters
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

  public int getQuestionId() {
    return questionId;
  }

  public void setQuestionId(int questionId) {
    this.questionId = questionId;
  }
}