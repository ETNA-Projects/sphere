package com.quest.etna.mapper;

import com.quest.etna.dto.DocumentRequestDto;
import com.quest.etna.dto.DocumentResponseDto;
import com.quest.etna.model.Document;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

  // Document -> DocumentResponseDto
  @Mapping(target = "chapterName", source = "chapter.chapterName")
  @Mapping(target = "creatorUsername", source = "creator.username")
  DocumentResponseDto toDocumentResponseDto(Document document);

  // DocumentRequestDto -> Document
  @Mapping(target = "chapter", ignore = true)
  @Mapping(target = "creator", ignore = true)
  @Mapping(target = "id", ignore = true)
  Document toDocument(DocumentRequestDto documentRequestDto);
}