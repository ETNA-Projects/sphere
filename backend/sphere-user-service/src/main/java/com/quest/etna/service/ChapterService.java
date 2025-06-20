package com.quest.etna.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quest.etna.dto.ChapterRequestDto;
import com.quest.etna.dto.ChapterResponseDto;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.interfaces.IChapterService;
import com.quest.etna.mapper.ChapterMapper;
import com.quest.etna.model.Chapter;
import com.quest.etna.model.User;
import com.quest.etna.repositories.ChapterRepository;

@Service
public class ChapterService implements IChapterService {

  @Autowired
  private ChapterRepository chapterRepository;

  @Autowired
  private ChapterMapper chapterMapper;

  @Override
  public List<ChapterResponseDto> getAll(User user) {
    return chapterRepository.findAll().stream()
        .map(chapterMapper::toChapterResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public ChapterResponseDto getById(int id, User user) {
    Chapter chapter = chapterRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter not found with id: " + id));
    return chapterMapper.toChapterResponseDto(chapter);
  }

  @Override
  public ChapterResponseDto create(ChapterRequestDto chapterDto, User user) {
    Chapter chapter = chapterMapper.toChapter(chapterDto);
    Chapter savedChapter = chapterRepository.save(chapter);
    return chapterMapper.toChapterResponseDto(savedChapter);
  }

  @Override
  public ChapterResponseDto update(int id, ChapterRequestDto chapterDto, User user) {
    Chapter chapter = chapterMapper.toChapter(chapterDto);
    chapter.setId(id);
    Chapter updatedChapter = chapterRepository.save(chapter);
    return chapterMapper.toChapterResponseDto(updatedChapter);
  }

  @Override
  public void delete(int id, User user) {
    chapterRepository.deleteById(id);
  }

  @Override
  public List<ChapterResponseDto> getByCourse(int courseId, User user) {
    return chapterRepository.findByCourseId(courseId).stream()
        .map(chapterMapper::toChapterResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ChapterResponseDto> searchByName(String name, User user) {
    return chapterRepository.findByChapterNameContainingIgnoreCase(name).stream()
        .map(chapterMapper::toChapterResponseDto)
        .collect(Collectors.toList());
  }
}