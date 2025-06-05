package com.quest.etna.interfaces;

import com.quest.etna.dto.ChapterDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IChapterService {

  List<ChapterDto> getAll(User user);

  ChapterDto getById(int id, User user);

  ChapterDto create(ChapterDto chapterDto, User user);

  ChapterDto update(int id, ChapterDto chapterDto, User user);

  void delete(int id, User user);

  List<ChapterDto> getByCourse(int courseId, User user);

  List<ChapterDto> searchByName(String name, User user);
}