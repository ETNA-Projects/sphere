package com.quest.etna.interfaces;

import com.quest.etna.dto.QuizDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IQuizService {

  List<QuizDto> getAll(User user);

  QuizDto getById(int id, User user);

  QuizDto create(QuizDto quizDto, User user);

  QuizDto update(int id, QuizDto quizDto, User user);

  void delete(int id, User user);

  List<QuizDto> getByChapter(int chapterId, User user);

  List<QuizDto> getByCreator(int creatorId, User user);

  List<QuizDto> searchByTitle(String title, User user);
}