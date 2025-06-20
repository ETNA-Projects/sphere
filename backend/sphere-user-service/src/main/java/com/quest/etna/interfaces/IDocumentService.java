package com.quest.etna.interfaces;

import com.quest.etna.dto.DocumentRequestDto;
import com.quest.etna.dto.DocumentResponseDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IDocumentService {

  List<DocumentResponseDto> getAll(User user);

  DocumentResponseDto getById(int id, User user);

  DocumentResponseDto create(DocumentRequestDto documentDto, User user);

  DocumentResponseDto update(int id, DocumentRequestDto documentDto, User user);

  void delete(int id, User user);

  List<DocumentResponseDto> getByChapter(int chapterId, User user);

  List<DocumentResponseDto> getByCreator(int creatorId, User user);

  List<DocumentResponseDto> searchByFileName(String fileName, User user);
}