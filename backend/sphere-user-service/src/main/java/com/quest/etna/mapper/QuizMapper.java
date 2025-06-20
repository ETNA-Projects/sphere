package com.quest.etna.mapper;

import com.quest.etna.dto.QuizRequestDto;
import com.quest.etna.dto.QuizResponseDto;
import com.quest.etna.model.Quiz;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface QuizMapper {

  // Quiz -> QuizResponseDto
  @Mapping(target = "chapterName", source = "chapter.chapterName")
  @Mapping(target = "creatorUsername", source = "creator.username")
  QuizResponseDto toQuizResponseDto(Quiz quiz);

  // QuizRequestDto -> Quiz
  @Mapping(target = "chapter", ignore = true)
  @Mapping(target = "creator", ignore = true)
  @Mapping(target = "id", ignore = true)
  Quiz toQuiz(QuizRequestDto quizRequestDto);
}
