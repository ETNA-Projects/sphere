package com.quest.etna.interfaces;

import com.quest.etna.dto.QuizAnswerDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IQuizAnswerService {

  List<QuizAnswerDto> getAll(User user);

  QuizAnswerDto getById(int id, User user);

  QuizAnswerDto create(QuizAnswerDto answerDto, User user);

  QuizAnswerDto update(int id, QuizAnswerDto answerDto, User user);

  void delete(int id, User user);

  List<QuizAnswerDto> getByQuestion(int questionId, User user);

  List<QuizAnswerDto> getByCorrect(boolean correct, User user);

  List<QuizAnswerDto> getByQuestionAndCorrect(int questionId, boolean correct, User user);
}