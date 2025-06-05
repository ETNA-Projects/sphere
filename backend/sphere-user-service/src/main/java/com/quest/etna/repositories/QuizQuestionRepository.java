package com.quest.etna.repositories;

import com.quest.etna.model.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Integer> {

  List<QuizQuestion> findByQuizId(int quizId);

  List<QuizQuestion> findByStatementContainingIgnoreCase(String statement);
}