package com.quest.etna.interfaces;

import java.util.List;

import org.springframework.stereotype.Service;

import com.quest.etna.dto.ExerciseRequestDto;
import com.quest.etna.dto.ExerciseResponseDto;
import com.quest.etna.model.User;

public interface IExerciseService {

  List<ExerciseResponseDto> getAll(User user);

  ExerciseResponseDto getById(int id, User user);

  ExerciseResponseDto create(ExerciseRequestDto exerciseDto, User user);

  ExerciseResponseDto update(int id, ExerciseRequestDto exerciseDto, User user);

  void delete(int id, User user);

  List<ExerciseResponseDto> getByChapter(int chapterId, User user);

  List<ExerciseResponseDto> getByCreator(int creatorId, User user);

  List<ExerciseResponseDto> searchByTitle(String title, User user);
}