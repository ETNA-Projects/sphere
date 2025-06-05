package com.quest.etna.repositories;

import com.quest.etna.model.QuizAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Integer> {

  List<QuizAnswer> findByQuestionId(int questionId);

  List<QuizAnswer> findByCorrect(boolean correct);

  List<QuizAnswer> findByQuestionIdAndCorrect(int questionId, boolean correct);
}