package com.quest.etna.interfaces;

import com.quest.etna.dto.ExerciseDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IExerciseService {

  List<ExerciseDto> getAll(User user);

  ExerciseDto getById(int id, User user);

  ExerciseDto create(ExerciseDto exerciseDto, User user);

  ExerciseDto update(int id, ExerciseDto exerciseDto, User user);

  void delete(int id, User user);

  List<ExerciseDto> getByChapter(int chapterId, User user);

  List<ExerciseDto> getByCreator(int creatorId, User user);

  List<ExerciseDto> searchByTitle(String title, User user);
}