package com.quest.etna.interfaces;

import java.util.List;

import com.quest.etna.dto.QuizRequestDto;
import com.quest.etna.dto.QuizResponseDto;
import com.quest.etna.model.User;

public interface IQuizService {

  List<QuizResponseDto> getAll(User user);

  QuizResponseDto getById(int id, User user);

  QuizResponseDto create(QuizRequestDto quizDto, User user);

  QuizResponseDto update(int id, QuizRequestDto quizDto, User user);

  void delete(int id, User user);

  List<QuizResponseDto> getByChapter(int chapterId, User user);

  List<QuizResponseDto> getByCreator(int creatorId, User user);

  List<QuizResponseDto> searchByTitle(String title, User user);
}