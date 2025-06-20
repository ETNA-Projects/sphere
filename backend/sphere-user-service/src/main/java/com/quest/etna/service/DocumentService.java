package com.quest.etna.service;

import com.quest.etna.dto.DocumentRequestDto;
import com.quest.etna.dto.DocumentResponseDto;
import com.quest.etna.model.Document;
import com.quest.etna.interfaces.IDocumentService;
import com.quest.etna.model.User;
import com.quest.etna.repositories.DocumentRepository;
import com.quest.etna.mapper.DocumentMapper;
import com.quest.etna.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentService implements IDocumentService {

  @Autowired
  private DocumentRepository documentRepository;

  @Autowired
  private DocumentMapper documentMapper;

  @Override
  public List<DocumentResponseDto> getAll(User user) {
    return documentRepository.findAll().stream()
        .map(documentMapper::toDocumentResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public DocumentResponseDto getById(int id, User user) {
    Document document = documentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
    return documentMapper.toDocumentResponseDto(document);
  }

  @Override
  public DocumentResponseDto create(DocumentRequestDto documentDto, User user) {
    Document document = documentMapper.toDocument(documentDto);
    document.setCreator(user);
    Document savedDocument = documentRepository.save(document);
    return documentMapper.toDocumentResponseDto(savedDocument);
  }

  @Override
  public DocumentResponseDto update(int id, DocumentRequestDto documentDto, User user) {
    Document existingDocument = documentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));

    Document document = documentMapper.toDocument(documentDto);
    document.setId(id);
    Document updatedDocument = documentRepository.save(document);
    return documentMapper.toDocumentResponseDto(updatedDocument);
  }

  @Override
  public void delete(int id, User user) {
    Document document = documentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));

    documentRepository.deleteById(id);
  }

  @Override
  public List<DocumentResponseDto> getByChapter(int chapterId, User user) {
    return documentRepository.findByChapterId(chapterId).stream()
        .map(documentMapper::toDocumentResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<DocumentResponseDto> getByCreator(int creatorId, User user) {
    return documentRepository.findByCreatorId(creatorId).stream()
        .map(documentMapper::toDocumentResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<DocumentResponseDto> searchByFileName(String fileName, User user) {
    return documentRepository.findByFileNameContainingIgnoreCase(fileName).stream()
        .map(documentMapper::toDocumentResponseDto)
        .collect(Collectors.toList());
  }
}