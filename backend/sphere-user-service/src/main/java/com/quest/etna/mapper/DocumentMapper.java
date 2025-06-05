package com.quest.etna.mapper;

import com.quest.etna.dto.DocumentDto;
import com.quest.etna.model.Document;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

  DocumentMapper INSTANCE = Mappers.getMapper(DocumentMapper.class);

  // Document -> DocumentDto
  @Mapping(target = "chapterId", source = "chapter.id")
  @Mapping(target = "creatorId", source = "creator.id")
  DocumentDto toDocumentDto(Document document);

  // DocumentDto -> Document
  @Mapping(target = "chapter", ignore = true)
  @Mapping(target = "creator", ignore = true)
  Document toDocument(DocumentDto documentDto);
}