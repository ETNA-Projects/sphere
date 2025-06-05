package com.quest.etna.repositories;

import com.quest.etna.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Integer> {

  List<Quiz> findByChapterId(int chapterId);

  List<Quiz> findByCreatorId(int creatorId);

  List<Quiz> findByTitleContainingIgnoreCase(String title);
}