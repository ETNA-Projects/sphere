package com.quest.etna.service;

import com.quest.etna.dto.QuizDto;
import com.quest.etna.model.Quiz;
import com.quest.etna.model.User;
import com.quest.etna.interfaces.IQuizService;
import com.quest.etna.repositories.QuizRepository;
import com.quest.etna.mapper.QuizMapper;
import com.quest.etna.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuizService implements IQuizService {

  @Autowired
  private QuizRepository quizRepository;

  @Autowired
  private QuizMapper quizMapper;

  @Override
  public List<QuizDto> getAll(User user) {
    return quizRepository.findAll().stream()
        .map(quizMapper::toQuizDto)
        .collect(Collectors.toList());
  }

  @Override
  public QuizDto getById(int id, User user) {
    Quiz quiz = quizRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));
    return quizMapper.toQuizDto(quiz);
  }

  @Override
  public QuizDto create(QuizDto quizDto, User user) {
    Quiz quiz = quizMapper.toQuiz(quizDto);
    quiz.setCreator(user);
    Quiz savedQuiz = quizRepository.save(quiz);
    return quizMapper.toQuizDto(savedQuiz);
  }

  @Override
  public QuizDto update(int id, QuizDto quizDto, User user) {
    Quiz existingQuiz = quizRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));

    Quiz quiz = quizMapper.toQuiz(quizDto);
    quiz.setId(id);
    Quiz updatedQuiz = quizRepository.save(quiz);
    return quizMapper.toQuizDto(updatedQuiz);
  }

  @Override
  public void delete(int id, User user) {
    Quiz quiz = quizRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));

    quizRepository.deleteById(id);
  }

  @Override
  public List<QuizDto> getByChapter(int chapterId, User user) {
    return quizRepository.findByChapterId(chapterId).stream()
        .map(quizMapper::toQuizDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<QuizDto> getByCreator(int creatorId, User user) {
    return quizRepository.findByCreatorId(creatorId).stream()
        .map(quizMapper::toQuizDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<QuizDto> searchByTitle(String title, User user) {
    return quizRepository.findByTitleContainingIgnoreCase(title).stream()
        .map(quizMapper::toQuizDto)
        .collect(Collectors.toList());
  }

  public Quiz getQuizEntityById(int id, User user) {
    Quiz quiz = quizRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));
    // Optionnel : vérifier que l'utilisateur a le droit d'accéder à ce quiz
    return quiz;
  }
}