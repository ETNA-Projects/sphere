package com.quest.etna.mapper;

import com.quest.etna.dto.ExerciseDto;
import com.quest.etna.model.Exercise;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ExerciseMapper {

  ExerciseMapper INSTANCE = Mappers.getMapper(ExerciseMapper.class);

  // Exercise -> ExerciseDto
  @Mapping(target = "chapterId", source = "chapter.id")
  @Mapping(target = "creatorId", source = "creator.id")
  ExerciseDto toExerciseDto(Exercise exercise);

  // ExerciseDto -> Exercise
  @Mapping(target = "chapter", ignore = true)
  @Mapping(target = "creator", ignore = true)
  Exercise toExercise(ExerciseDto exerciseDto);
}