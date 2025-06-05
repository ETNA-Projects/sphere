package com.quest.etna.mapper;

import com.quest.etna.dto.QuizAnswerDto;
import com.quest.etna.model.QuizAnswer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface QuizAnswerMapper {

  QuizAnswerMapper INSTANCE = Mappers.getMapper(QuizAnswerMapper.class);

  // QuizAnswer -> QuizAnswerDto
  @Mapping(target = "questionId", source = "question.id")
  QuizAnswerDto toQuizAnswerDto(QuizAnswer quizAnswer);

  // QuizAnswerDto -> QuizAnswer
  @Mapping(target = "question", ignore = true)
  QuizAnswer toQuizAnswer(QuizAnswerDto quizAnswerDto);
}