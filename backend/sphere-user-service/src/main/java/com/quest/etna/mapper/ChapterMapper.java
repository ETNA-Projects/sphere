package com.quest.etna.mapper;

import com.quest.etna.dto.ChapterRequestDto;
import com.quest.etna.dto.ChapterResponseDto;
import com.quest.etna.model.Chapter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ChapterMapper {

  // Chapter -> ChapterResponseDto
  @Mapping(target = "courseName", source = "course.courseName")
  ChapterResponseDto toChapterResponseDto(Chapter chapter);

  // ChapterRequestDto -> Chapter
  @Mapping(target = "course", ignore = true)
  @Mapping(target = "contents", ignore = true)
  @Mapping(target = "id", ignore = true)
  Chapter toChapter(ChapterRequestDto chapterRequestDto);
}