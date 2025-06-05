package com.quest.etna.interfaces;

import com.quest.etna.dto.QuizQuestionDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IQuizQuestionService {

  List<QuizQuestionDto> getAll(User user);

  QuizQuestionDto getById(int id, User user);

  QuizQuestionDto create(QuizQuestionDto questionDto, User user);

  QuizQuestionDto update(int id, QuizQuestionDto questionDto, User user);

  void delete(int id, User user);

  List<QuizQuestionDto> getByQuiz(int quizId, User user);

  List<QuizQuestionDto> searchByStatement(String statement, User user);
}