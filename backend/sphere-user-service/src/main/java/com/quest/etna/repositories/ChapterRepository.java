package com.quest.etna.repositories;

import com.quest.etna.model.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Integer> {

  List<Chapter> findByCourseId(int courseId);

  List<Chapter> findByChapterNameContainingIgnoreCase(String chapterName);
}