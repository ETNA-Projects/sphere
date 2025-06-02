package com.quest.etna.mapper;

import com.quest.etna.dto.QuizQuestionDto;
import com.quest.etna.model.QuizQuestion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface QuizQuestionMapper {

  QuizQuestionMapper INSTANCE = Mappers.getMapper(QuizQuestionMapper.class);

  // QuizQuestion -> QuizQuestionDto
  @Mapping(target = "quizId", source = "quiz.id")
  QuizQuestionDto toQuizQuestionDto(QuizQuestion quizQuestion);

  // QuizQuestionDto -> QuizQuestion
  @Mapping(target = "quiz", ignore = true)
  @Mapping(target = "answers", ignore = true)
  QuizQuestion toQuizQuestion(QuizQuestionDto quizQuestionDto);
}