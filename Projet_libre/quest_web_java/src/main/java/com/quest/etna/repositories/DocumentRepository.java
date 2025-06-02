package com.quest.etna.repositories;

import com.quest.etna.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Integer> {

  List<Document> findByChapterId(int chapterId);

  List<Document> findByCreatorId(int creatorId);

  List<Document> findByFileNameContainingIgnoreCase(String fileName);
}