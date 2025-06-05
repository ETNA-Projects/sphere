package com.quest.etna.service;

import com.quest.etna.dto.ChapterDto;
import com.quest.etna.interfaces.IChapterService;
import com.quest.etna.model.Chapter;
import com.quest.etna.model.User;
import com.quest.etna.repositories.ChapterRepository;
import com.quest.etna.mapper.ChapterMapper;
import com.quest.etna.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChapterService implements IChapterService {

  @Autowired
  private ChapterRepository chapterRepository;

  @Autowired
  private ChapterMapper chapterMapper;

  @Override
  public List<ChapterDto> getAll(User user) {
    return chapterRepository.findAll().stream()
        .map(chapterMapper::toChapterDto)
        .collect(Collectors.toList());
  }

  @Override
  public ChapterDto getById(int id, User user) {
    Chapter chapter = chapterRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter not found with id: " + id));
    return chapterMapper.toChapterDto(chapter);
  }

  @Override
  public ChapterDto create(ChapterDto chapterDto, User user) {
    Chapter chapter = chapterMapper.toChapter(chapterDto);
    Chapter savedChapter = chapterRepository.save(chapter);
    return chapterMapper.toChapterDto(savedChapter);
  }

  @Override
  public ChapterDto update(int id, ChapterDto chapterDto, User user) {
    Chapter existingChapter = chapterRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter not found with id: " + id));

    Chapter chapter = chapterMapper.toChapter(chapterDto);
    chapter.setId(id);
    Chapter updatedChapter = chapterRepository.save(chapter);
    return chapterMapper.toChapterDto(updatedChapter);
  }

  @Override
  public void delete(int id, User user) {
    Chapter chapter = chapterRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter not found with id: " + id));

    chapterRepository.deleteById(id);
  }

  @Override
  public List<ChapterDto> getByCourse(int courseId, User user) {
    return chapterRepository.findByCourseId(courseId).stream()
        .map(chapterMapper::toChapterDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ChapterDto> searchByName(String name, User user) {
    return chapterRepository.findByChapterNameContainingIgnoreCase(name).stream()
        .map(chapterMapper::toChapterDto)
        .collect(Collectors.toList());
  }
}