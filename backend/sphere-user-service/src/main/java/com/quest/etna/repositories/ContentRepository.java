package com.quest.etna.repositories;

import com.quest.etna.model.Content;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentRepository extends JpaRepository<Content, Integer> {

  List<Content> findByChapterId(int chapterId);

  List<Content> findByCreatorId(int creatorId);

  List<Content> findByTitleContainingIgnoreCase(String title);
}