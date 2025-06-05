package com.quest.etna.mapper;

import com.quest.etna.dto.ChapterDto;
import com.quest.etna.model.Chapter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ChapterMapper {

  ChapterMapper INSTANCE = Mappers.getMapper(ChapterMapper.class);

  // Chapter -> ChapterDto
  @Mapping(target = "courseId", source = "course.id")
  ChapterDto toChapterDto(Chapter chapter);

  // ChapterDto -> Chapter
  @Mapping(target = "course", ignore = true)
  @Mapping(target = "contents", ignore = true)
  Chapter toChapter(ChapterDto chapterDto);
}