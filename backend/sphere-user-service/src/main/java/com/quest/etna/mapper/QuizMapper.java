package com.quest.etna.mapper;

import com.quest.etna.dto.QuizDto;
import com.quest.etna.model.Quiz;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface QuizMapper {

  QuizMapper INSTANCE = Mappers.getMapper(QuizMapper.class);

  // Quiz -> QuizDto
  @Mapping(target = "chapterId", source = "chapter.id")
  @Mapping(target = "creatorId", source = "creator.id")
  QuizDto toQuizDto(Quiz quiz);

  // QuizDto -> Quiz
  @Mapping(target = "chapter", ignore = true)
  @Mapping(target = "creator", ignore = true)
  @Mapping(target = "questions", ignore = true)
  Quiz toQuiz(QuizDto quizDto);
}
