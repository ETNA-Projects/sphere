package com.quest.etna.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quest.etna.dto.ExerciseRequestDto;
import com.quest.etna.dto.ExerciseResponseDto;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.interfaces.IExerciseService;
import com.quest.etna.mapper.ExerciseMapper;
import com.quest.etna.model.Exercise;
import com.quest.etna.model.User;
import com.quest.etna.repositories.ExerciseRepository;

@Service
public class ExerciseService implements IExerciseService {

  @Autowired
  private ExerciseRepository exerciseRepository;

  @Autowired
  private ExerciseMapper exerciseMapper;

  @Override
  public List<ExerciseResponseDto> getAll(User user) {
    return exerciseRepository.findAll().stream()
        .map(exerciseMapper::toExerciseResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public ExerciseResponseDto getById(int id, User user) {
    Exercise exercise = exerciseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Exercise not found with id: " + id));
    return exerciseMapper.toExerciseResponseDto(exercise);
  }

  @Override
  public ExerciseResponseDto create(ExerciseRequestDto exerciseDto, User user) {
    Exercise exercise = exerciseMapper.toExercise(exerciseDto);
    exercise.setCreator(user);
    Exercise savedExercise = exerciseRepository.save(exercise);
    return exerciseMapper.toExerciseResponseDto(savedExercise);
  }

  @Override
  public ExerciseResponseDto update(int id, ExerciseRequestDto exerciseDto, User user) {
    Exercise existingExercise = exerciseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Exercise not found with id: " + id));

    Exercise exercise = exerciseMapper.toExercise(exerciseDto);
    exercise.setId(id);
    Exercise updatedExercise = exerciseRepository.save(exercise);
    return exerciseMapper.toExerciseResponseDto(updatedExercise);
  }

  @Override
  public void delete(int id, User user) {
    Exercise exercise = exerciseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Exercise not found with id: " + id));

    exerciseRepository.deleteById(id);
  }

  @Override
  public List<ExerciseResponseDto> getByChapter(int chapterId, User user) {
    return exerciseRepository.findByChapterId(chapterId).stream()
        .map(exerciseMapper::toExerciseResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ExerciseResponseDto> getByCreator(int creatorId, User user) {
    return exerciseRepository.findByCreatorId(creatorId).stream()
        .map(exerciseMapper::toExerciseResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ExerciseResponseDto> searchByTitle(String title, User user) {
    return exerciseRepository.findByTitleContainingIgnoreCase(title).stream()
        .map(exerciseMapper::toExerciseResponseDto)
        .collect(Collectors.toList());
  }
}