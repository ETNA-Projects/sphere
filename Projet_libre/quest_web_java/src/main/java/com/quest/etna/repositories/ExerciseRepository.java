package com.quest.etna.repositories;

import com.quest.etna.model.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Integer> {

  List<Exercise> findByChapterId(int chapterId);

  List<Exercise> findByCreatorId(int creatorId);

  List<Exercise> findByTitleContainingIgnoreCase(String title);
}