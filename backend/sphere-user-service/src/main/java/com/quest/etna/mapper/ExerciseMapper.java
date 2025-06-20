package com.quest.etna.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.quest.etna.dto.ExerciseRequestDto;
import com.quest.etna.dto.ExerciseResponseDto;
import com.quest.etna.model.Exercise;

@Mapper(componentModel = "spring")
public interface ExerciseMapper {

  // Exercise -> ExerciseResponseDto
  @Mapping(target = "chapterName", source = "chapter.chapterName")
  @Mapping(target = "creatorUsername", source = "creator.username")
  ExerciseResponseDto toExerciseResponseDto(Exercise exercise);

  // ExerciseRequestDto -> Exercise
  @Mapping(target = "chapter", ignore = true)
  @Mapping(target = "creator", ignore = true)
  @Mapping(target = "id", ignore = true)
  Exercise toExercise(ExerciseRequestDto exerciseRequestDto);
}