package com.quest.etna.interfaces;

import com.quest.etna.dto.DocumentDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IDocumentService {

  List<DocumentDto> getAll(User user);

  DocumentDto getById(int id, User user);

  DocumentDto create(DocumentDto documentDto, User user);

  DocumentDto update(int id, DocumentDto documentDto, User user);

  void delete(int id, User user);

  List<DocumentDto> getByChapter(int chapterId, User user);

  List<DocumentDto> getByCreator(int creatorId, User user);

  List<DocumentDto> searchByFileName(String fileName, User user);
}