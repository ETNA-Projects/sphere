package com.quest.etna.service;

import com.quest.etna.dto.ExerciseDto;
import com.quest.etna.model.Exercise;
import com.quest.etna.model.User;
import com.quest.etna.interfaces.IExerciseService;
import com.quest.etna.repositories.ExerciseRepository;
import com.quest.etna.mapper.ExerciseMapper;
import com.quest.etna.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExerciseService implements IExerciseService {

  @Autowired
  private ExerciseRepository exerciseRepository;

  @Autowired
  private ExerciseMapper exerciseMapper;

  @Override
  public List<ExerciseDto> getAll(User user) {
    return exerciseRepository.findAll().stream()
        .map(exerciseMapper::toExerciseDto)
        .collect(Collectors.toList());
  }

  @Override
  public ExerciseDto getById(int id, User user) {
    Exercise exercise = exerciseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Exercise not found with id: " + id));
    return exerciseMapper.toExerciseDto(exercise);
  }

  @Override
  public ExerciseDto create(ExerciseDto exerciseDto, User user) {
    Exercise exercise = exerciseMapper.toExercise(exerciseDto);
    exercise.setCreator(user);
    Exercise savedExercise = exerciseRepository.save(exercise);
    return exerciseMapper.toExerciseDto(savedExercise);
  }

  @Override
  public ExerciseDto update(int id, ExerciseDto exerciseDto, User user) {
    Exercise existingExercise = exerciseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Exercise not found with id: " + id));

    Exercise exercise = exerciseMapper.toExercise(exerciseDto);
    exercise.setId(id);
    Exercise updatedExercise = exerciseRepository.save(exercise);
    return exerciseMapper.toExerciseDto(updatedExercise);
  }

  @Override
  public void delete(int id, User user) {
    Exercise exercise = exerciseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Exercise not found with id: " + id));

    exerciseRepository.deleteById(id);
  }

  @Override
  public List<ExerciseDto> getByChapter(int chapterId, User user) {
    return exerciseRepository.findByChapterId(chapterId).stream()
        .map(exerciseMapper::toExerciseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ExerciseDto> getByCreator(int creatorId, User user) {
    return exerciseRepository.findByCreatorId(creatorId).stream()
        .map(exerciseMapper::toExerciseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ExerciseDto> searchByTitle(String title, User user) {
    return exerciseRepository.findByTitleContainingIgnoreCase(title).stream()
        .map(exerciseMapper::toExerciseDto)
        .collect(Collectors.toList());
  }
}