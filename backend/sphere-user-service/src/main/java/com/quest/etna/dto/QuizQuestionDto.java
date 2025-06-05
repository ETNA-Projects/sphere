package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class QuizQuestionDto {

  @JsonProperty("id")
  private int id;

  @JsonProperty("statement")
  private String statement;

  @JsonProperty("quizId")
  private int quizId;

  @JsonProperty("answers")
  private List<QuizAnswerDto> answers;

  // Constructeurs
  public QuizQuestionDto() {
  }

  public QuizQuestionDto(int id, String statement, int quizId) {
    this.id = id;
    this.statement = statement;
    this.quizId = quizId;
  }

  // Getters et Setters
  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getStatement() {
    return statement;
  }

  public void setStatement(String statement) {
    this.statement = statement;
  }

  public int getQuizId() {
    return quizId;
  }

  public void setQuizId(int quizId) {
    this.quizId = quizId;
  }

  public List<QuizAnswerDto> getAnswers() {
    return answers;
  }

  public void setAnswers(List<QuizAnswerDto> answers) {
    this.answers = answers;
  }
}