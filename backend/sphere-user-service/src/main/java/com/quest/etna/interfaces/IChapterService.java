package com.quest.etna.interfaces;

import java.util.List;

import com.quest.etna.dto.ChapterRequestDto;
import com.quest.etna.dto.ChapterResponseDto;
import com.quest.etna.model.User;

public interface IChapterService {

  List<ChapterResponseDto> getAll(User user);

  ChapterResponseDto getById(int id, User user);

  ChapterResponseDto create(ChapterRequestDto chapterDto, User user);

  ChapterResponseDto update(int id, ChapterRequestDto chapterDto, User user);

  void delete(int id, User user);

  List<ChapterResponseDto> getByCourse(int courseId, User user);

  List<ChapterResponseDto> searchByName(String name, User user);
}